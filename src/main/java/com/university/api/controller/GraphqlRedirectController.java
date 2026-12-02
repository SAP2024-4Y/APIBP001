package com.university.api.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/graphql")
public class GraphqlRedirectController {

    @GetMapping
    public void redirectToGraphiql(HttpServletResponse response) throws IOException {
        response.sendRedirect("/graphiql");
    }
}
