package com.example.E_commerce_Backend.filter;


import com.example.E_commerce_Backend.entities.Role;
import com.example.E_commerce_Backend.entities.User;
import com.example.E_commerce_Backend.repository.UserRepository;
import com.example.E_commerce_Backend.services.AuthServices;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;

/*
This file is a Spring Boot Filter.
A filter runs before your controller (before your API endpoint runs).

It is used to:
✅ Check if a request is allowed or not
✅ Validate token (JWT)
✅ Check user role (Admin or Customer)
✅ Stop unauthorized users
*/

@WebFilter(urlPatterns = {"/api/*", "/admin/*"})
@Component
/*
@WebFilter → This tells Spring that this filter should be applied to all URLs starting with /api/ and /admin/.
urlPatterns = {"/api/*", "/admin/*"} → means this filter runs for any request starting with /api/ or /admin/.

@Component → Makes it a Spring-managed bean, so it’s automatically created and used by the framework.

implements Filter → Comes from jakarta.servlet.Filter. It means this class must override the doFilter() method to define custom filtering logic.
*/


public class AuthenticationFilter implements Filter {

    //logger → Used to print logs (info, error, debug) in console or log files.
    /**
     It helps us see what’s happening inside the program
     It helps find problems easily when something fails
     It’s more powerful than System.out.println()
     */
    //AuthServices → likely a service class that handles JWT token creation, validation, and extracting username.
    //UserRepository → to fetch user details from the database.
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationFilter.class);
    private final AuthServices authService;
    private final UserRepository userRepository;

    //ALLOWED_ORIGIN → Only this frontend origin (React app at port 5174) can access the backend.
    private static final String ALLOWED_ORIGIN = "http://localhost:5173";
    //UNAUTHENTICATED_PATHS → These endpoints are open (no token required) — used for register and login.
    private static final String[] UNAUTHENTICATED_PATHS = {
            "/api/users/register",
            "/api/auth/login",
            "/api/auth/logout"
            //That’s why these two paths are allowed without token validation.
    };

    public AuthenticationFilter(AuthServices authService, UserRepository userRepository) {
        //System.out.println("Filter Started.") → Just prints a message when the filter is initialized (for debugging).
        System.out.println("Filter Started.");
        this.authService = authService;
        this.userRepository = userRepository;
        //Constructor injection ensures dependencies are initialized when the filter is created.
    }

    @Override
    //The Filter interface comes from the Servlet API:
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException {

        //Every time someone calls your API, this method runs first.

        /*
        doFilter() → The main entry point called automatically for each request.
        It calls executeFilterLogic() where actual checking happens.
        If any unexpected error occurs, it logs the error and sends a 500 Internal Server Error.
        */
        try {
            executeFilterLogic(request, response, chain);
        } catch (Exception e) {
            logger.error("Unexpected error in AuthenticationFilter", e);
            //Convert requests servlet request to http servlet response.
            sendErrorResponse((HttpServletRequest) request, (HttpServletResponse) response,
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Internal server error");
        }
    }


    //Main Filter Logic (executeFilterLogic)
    //This method contains all the authentication and authorization logic.
    private void executeFilterLogic(ServletRequest request, ServletResponse response,
                                    FilterChain chain) throws IOException, ServletException {

        /*
        Servlet uses generic ServletRequest, but we cast them to HttpServletRequest and HttpServletResponse to access HTTP-specific methods.
        requestURI → Gives the path (like /api/products).
        logger.info → Logs which endpoint is being accessed.
        */
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // ✅ Always set CORS headers on every request
        setCORSHeaders(httpRequest, httpResponse);


        //Gets the current request URL path (like /api/products).
        //Logs it for debugging.
        String requestURI = httpRequest.getRequestURI();
        logger.info("Request URI: {}", requestURI);

        // Allow unauthenticated paths
        if (Arrays.asList(UNAUTHENTICATED_PATHS).contains(requestURI)) {
            /*
                 Arrays.asList() converts this array into a List (like ArrayList) so we can use List methods.
                 Why convert? Because arrays cannot call .contains() directly, but List can.
            */
            chain.doFilter(request, response); // allow request to continue
            return; // // stop this filter here


            /*
            If the request URL is in UNAUTHENTICATED_PATHS, it is allowed directly (no token check).
            chain.doFilter() → Passes control to the next filter or controller.
            */
        }

        // Handle preflight (OPTIONS) requests
        //"OPTIONS" → (special method used by browsers before making certain requests)
        if (httpRequest.getMethod().equalsIgnoreCase("OPTIONS")) {
            setCORSHeaders(httpRequest, httpResponse);
            return;
            /*
            Browsers send OPTIONS request before POST/PUT to check if CORS is allowed.
            This block handles those preflight checks and sets CORS headers.
            */
        }

        // Extract and validate the token
        String token = getAuthTokenFromCookies(httpRequest);
        System.out.println(token);
        //Extracts the JWT token from browser cookies named "authToken".
        //If token exists, it will be printed (for debugging).
        if (token == null || !authService.validateToken(token)) {
            sendErrorResponse(httpRequest, httpResponse, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized: Invalid or missing token");
            return;
            /*
            Checks if the token is present and valid using authService.
            If invalid or missing → send 401 Unauthorized response and stop the request.
            */
        }

        // Extract username and verify user
        String username = authService.extractUsername(token);
        Optional<User> userOptional = userRepository.findByUsername(username);
        if (userOptional.isEmpty()) {
            sendErrorResponse(httpRequest, httpResponse, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized: User not found");
            return;
            /*
            Extracts username from token payload.
            Finds that user in the database.
            If user doesn’t exist → 401 Unauthorized.
            */
        }

        // Get authenticated user and role
        User authenticatedUser = userOptional.get(); // Retrieves User object and their role (ADMIN, CUSTOMER, etc.).
        Role role = authenticatedUser.getRole(); // Logs the user and role for debugging.
        logger.info("Authenticated User: {}, Role: {}", authenticatedUser.getUsername(), role);
        //Retrieves the actual user object and its role (ADMIN, CUSTOMER, etc.).
        //Logs it for debugging.

        // Role-based access control
        if (requestURI.startsWith("/admin/") && role != Role.ADMIN) {
            sendErrorResponse(httpRequest, httpResponse, HttpServletResponse.SC_FORBIDDEN, "Forbidden: Admin access required");
            return;
        }

        /*
        Checks what type of path it is:
        /admin/* → only ADMIN users allowed.
        /api/* → only CUSTOMER users allowed.
        If role doesn’t match → returns 403 Forbidden.
         */

        if (requestURI.startsWith("/api/") && role != Role.CUSTOMER && role != Role.ADMIN) {
            sendErrorResponse(httpRequest, httpResponse, HttpServletResponse.SC_FORBIDDEN, "Forbidden: Customer access required");
            return;
        }

        // Attach user details to request
        httpRequest.setAttribute("authenticatedUser", authenticatedUser);
        //So later, any controller that receives this request can take that same data out using:
        chain.doFilter(request, response);
            /*
            Adds user info to request attributes so controllers can access it (request.getAttribute("authenticatedUser")).
            chain.doFilter() → passes the request onward if all checks passed.
            */
    }


    private void setCORSHeaders(HttpServletRequest request, HttpServletResponse response) {
        String origin = request.getHeader("Origin");
        if (origin != null && (origin.equals("http://localhost:5174") || origin.equals("http://localhost:5173"))) {
            response.setHeader("Access-Control-Allow-Origin", origin);
        } else {
            response.setHeader("Access-Control-Allow-Origin", ALLOWED_ORIGIN);
        }
        // Only http://localhost:5173 is allowed to use this backend
        response.setHeader("Vary", "Origin"); // helps avoid conflicts when multiple origins are used //Tells browser which headers can be used
        // Browser should re-check origin each time.
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        // These are the HTTP methods your backend allows the frontend to use.
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        // These are headers the frontend is allowed to send.
        response.setHeader("Access-Control-Allow-Credentials", "true"); // These are headers the frontend is allowed to send.
        // Allows cookies to be sent

        // setHeader is a method

//        response.setStatus(HttpServletResponse.SC_OK);
        /*
        Handles CORS (Cross-Origin Resource Sharing) configuration:
        Allows frontend at http://localhost:5174
        Allows specific methods and headers.;
        Allows sending cookies with requests.
        */
    }

    private void sendErrorResponse(HttpServletRequest request, HttpServletResponse response, int statusCode, String message) throws IOException {
        setCORSHeaders(request, response);
        response.setStatus(statusCode);
        response.getWriter().write(message);
        //Sends error message and HTTP status code to frontend (e.g. 401, 403, 500).
        /**
         response	The HTTP response object (the reply you send)
         getWriter()	Gives you a writer to write text inside that reply
         write(message)	Actually writes that message text to be sent back to the browser
         */
    }

    private String getAuthTokenFromCookies(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies(); // returns an array of all cookies sent by the browser.
        if (cookies != null) {
            return Arrays.stream(cookies)
                    .filter(cookie -> "authToken".equals(cookie.getName()))
                    .map(Cookie::getValue)
                    // .map(Cookie::getValue) → converts the Cookie object into its value.
                    //
                    //Example: For authToken=abcd.efgh.ijkl, getValue() will return "abcd.efgh.ijkl".
                    .findFirst()// Takes the first cookie in the stream (there should only be one authToken anyway).
                    .orElse(null);
            /*
            Gets cookies from the request.
            Finds the one named "authToken".
            Returns its value (the JWT).
            If not found → returns null.
            */
        }
        return null;
    }
}
