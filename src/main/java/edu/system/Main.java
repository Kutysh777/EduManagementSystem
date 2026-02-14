package edu.system;

import com.sun.net.httpserver.HttpServer;
import edu.system.config.SolidDemo;
import edu.system.controller.*;
import edu.system.repository.impl.*;
import edu.system.repository.interfaces.*;
import edu.system.service.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * Application entry point.
 * Wires all layers together manually (no Spring/DI framework).
 * Demonstrates DIP — services receive repository interfaces.
 */
public class Main {

    public static void main(String[] args) throws IOException {

        // ── 1. Create Repositories (implementations) ──────────────────
        UserRepository       userRepo       = new UserRepositoryImpl();
        CourseRepository     courseRepo     = new CourseRepositoryImpl();
        AssignmentRepository assignmentRepo = new AssignmentRepositoryImpl();
        GradeRepository      gradeRepo      = new GradeRepositoryImpl();

        // ── 2. Create Services (inject repository interfaces) ──────────
        UserService        userService   = new UserService(userRepo);
        CourseService      courseService = new CourseService(courseRepo, userRepo);
        AssignmentService  assignService = new AssignmentService(assignmentRepo, courseRepo);
        GradeService       gradeService  = new GradeService(gradeRepo, assignmentRepo, userRepo);
        ScholarshipService scholarService= new ScholarshipService(gradeRepo, assignmentRepo);

        // ── 3. Create Controllers (inject services) ────────────────────
        UserController        userCtrl    = new UserController(userService);
        CourseController      courseCtrl  = new CourseController(courseService);
        AssignmentController  assignCtrl  = new AssignmentController(assignService);
        GradeController       gradeCtrl   = new GradeController(gradeService);
        ScholarshipController scholarCtrl = new ScholarshipController(scholarService);

        // ── 4. Start HTTP Server on port 8080 ─────────────────────────
        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0);

        server.createContext("/api/users",        userCtrl);
        server.createContext("/api/courses",      courseCtrl);
        server.createContext("/api/assignments",  assignCtrl);
        server.createContext("/api/grades",       gradeCtrl);
        server.createContext("/api/scholarship",  scholarCtrl);

        // ── Раздаём frontend файлы ────────────────────────────────────
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();

            if (path.equals("/")) path = "/index.html";

            try {
                java.io.File file = new java.io.File("frontend" + path);

                if (!file.exists()) {
                    String resp = "404 Not Found";
                    exchange.sendResponseHeaders(404, resp.length());
                    exchange.getResponseBody().write(resp.getBytes());
                    exchange.getResponseBody().close();
                    return;
                }

                String contentType = "text/html";
                if (path.endsWith(".css")) contentType = "text/css";
                if (path.endsWith(".js"))  contentType = "application/javascript";

                byte[] bytes = java.nio.file.Files.readAllBytes(file.toPath());
                exchange.getResponseHeaders().set("Content-Type", contentType);
                exchange.sendResponseHeaders(200, bytes.length);
                exchange.getResponseBody().write(bytes);
                exchange.getResponseBody().close();

            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();

        System.out.println("========================================");
        System.out.println("  EduManagement System started!");
        System.out.println("  URL: http://localhost:8080");
        System.out.println("  API: http://localhost:8080/api/users");
        System.out.println("========================================");

        // ── 5. Initialize DataPool (in-memory collections) ────────────
        edu.system.datapool.DataPoolManager dataPool =
                new edu.system.datapool.DataPoolManager(
                        userRepo, courseRepo, assignmentRepo, gradeRepo);

        dataPool.printStats();

// ── 6. Print SOLID summary ────────────────────────────────────
        SolidDemo.printSolidSummary();

    }
}