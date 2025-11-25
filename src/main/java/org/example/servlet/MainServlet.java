package org.example.servlet;

import com.fasterxml.jackson.databind.ObjectMapper; // для сериализации в JSON
import org.example.controller.PostController;
import org.example.model.Post;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class MainServlet extends HttpServlet {
    private PostController controller;
    private ObjectMapper mapper;

    @Override
    public void init() {
        controller = new PostController(new org.example.service.PostService(new org.example.repository.PostRepository()));
        mapper = new ObjectMapper(); // инициализация Jackson
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String path = req.getRequestURI();
            String method = req.getMethod();

            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");

            if (method.equals("GET") && path.equals("/api/posts")) {
                // Получить все посты
                var posts = controller.all();
                mapper.writeValue(resp.getOutputStream(), posts);
                return;
            }

            if (method.equals("GET") && path.matches("/api/posts/\\d+")) {
                long id = Long.parseLong(path.substring(path.lastIndexOf("/") + 1));
                var post = controller.getById(id);
                mapper.writeValue(resp.getOutputStream(), post);
                return;
            }

            if (method.equals("POST") && path.equals("/api/posts")) {
                // Чтение POST-запроса и создание объекта Post
                Post post = mapper.readValue(req.getReader(), Post.class);
                Post savedPost = controller.save(post);
                mapper.writeValue(resp.getOutputStream(), savedPost);
                return;
            }

            if (method.equals("DELETE") && path.matches("/api/posts/\\d+")) {
                long id = Long.parseLong(path.substring(path.lastIndexOf("/") + 1));
                controller.removeById(id);
                resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
                return;
            }

            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}