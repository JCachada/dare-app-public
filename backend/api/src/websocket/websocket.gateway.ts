import {
  WebSocketGateway,
  WebSocketServer,
  OnGatewayInit,
  OnGatewayConnection,
  OnGatewayDisconnect,
  SubscribeMessage,
  MessageBody,
  ConnectedSocket,
} from '@nestjs/websockets';
import { Logger } from '@nestjs/common';
import { Server, Socket } from 'socket.io';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { Device } from '../entities/device.entity';

interface ClientInfo {
  sessionId: string;
  deviceId: string;
}

@WebSocketGateway({
  cors: {
    origin: true,
    credentials: true,
  },
  path: '/ws',
})
export class AppWebSocketGateway
  implements OnGatewayInit, OnGatewayConnection, OnGatewayDisconnect
{
  @WebSocketServer()
  server: Server;

  private logger: Logger = new Logger('WebSocketGateway');
  private clients: Map<string, ClientInfo> = new Map();

  constructor(
    @InjectRepository(Device)
    private deviceRepository: Repository<Device>,
  ) {}

  afterInit(server: Server) {
    this.logger.log('WebSocket Gateway initialized');
  }

  async handleConnection(client: Socket, ...args: any[]) {
    try {
      const sessionId = client.handshake.query.sessionId as string;
      const deviceId = client.handshake.query.deviceId as string;

      if (!sessionId || !deviceId) {
        this.logger.warn(`Client ${client.id} missing sessionId or deviceId`);
        client.disconnect();
        return;
      }

      // Verify device exists and belongs to session
      const device = await this.deviceRepository.findOne({
        where: { id: deviceId, sessionId },
      });

      if (!device) {
        this.logger.warn(`Invalid device ${deviceId} for session ${sessionId}`);
        client.disconnect();
        return;
      }

      // Update last seen
      await this.deviceRepository.update(deviceId, { lastSeenAt: new Date() });

      // Store client info
      this.clients.set(client.id, { sessionId, deviceId });

      // Join session room
      client.join(`session:${sessionId}`);

      this.logger.log(
        `Client ${client.id} connected: device ${deviceId} in session ${sessionId}`,
      );
    } catch (error) {
      this.logger.error('Connection error:', error);
      client.disconnect();
    }
  }

  handleDisconnect(client: Socket) {
    const clientInfo = this.clients.get(client.id);
    if (clientInfo) {
      this.logger.log(
        `Client ${client.id} disconnected: device ${clientInfo.deviceId}`,
      );
      this.clients.delete(client.id);
    }
  }

  @SubscribeMessage('ping')
  handlePing(@ConnectedSocket() client: Socket): string {
    return 'pong';
  }

  // Method to emit events to all clients in a session
  emitToSession(sessionId: string, event: string, data: any) {
    this.server.to(`session:${sessionId}`).emit(event, data);
    this.logger.debug(`Emitted ${event} to session ${sessionId}:`, data);
  }

  // Method to emit events to specific device
  emitToDevice(sessionId: string, deviceId: string, event: string, data: any) {
    // Find client socket for this device
    for (const [socketId, clientInfo] of this.clients.entries()) {
      if (
        clientInfo.sessionId === sessionId &&
        clientInfo.deviceId === deviceId
      ) {
        this.server.to(socketId).emit(event, data);
        this.logger.debug(`Emitted ${event} to device ${deviceId}:`, data);
        return;
      }
    }
    this.logger.debug(
      `Device ${deviceId} not connected, event ${event} not sent`,
    );
  }
}
