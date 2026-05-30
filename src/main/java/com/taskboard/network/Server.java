package com.taskboard.network;

import com.taskboard.service.TaskBoard;
import com.taskboard.storage.FileStorage;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Socket 服务端 — 监听端口，接受客户端连接。
 *
 * Java 知识点：
 * - ServerSocket：监听指定端口，等待客户端连接
 * - accept()：阻塞等待，直到有客户端连接
 * - 每个连接创建一个线程（ClientHandler）
 * - CopyOnWriteArrayList：线程安全的列表，适合读多写少
 *
 * 用法: java Server [端口号]
 */
public class Server {

    private final int port;
    private final TaskBoard board;
    private final CopyOnWriteArrayList<ClientHandler> clients;
    private int userCounter = 0;

    public Server(int port) {
        this.port = port;
        this.board = new TaskBoard(new FileStorage("data/server_tasks.txt"));
        this.clients = new CopyOnWriteArrayList<>();
    }

    public void start() {
        System.out.println("服务器启动，监听端口: " + port);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("等待客户端连接...\n");

            while (true) {
                // accept() 阻塞：等一个客户端连上来
                Socket socket = serverSocket.accept();
                userCounter++;
                String userId = "user" + userCounter;

                System.out.println("新连接: " + userId + " (" + socket.getRemoteSocketAddress() + ")");

                // 为每个客户端创建一个处理线程
                ClientHandler handler = new ClientHandler(socket, board, clients, userId);
                clients.add(handler);

                Thread thread = new Thread(handler);
                thread.setDaemon(true); // 守护线程：主线程退出时自动结束
                thread.start();
            }
        } catch (IOException e) {
            System.err.println("服务器错误: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 9999;
        new Server(port).start();
    }
}
