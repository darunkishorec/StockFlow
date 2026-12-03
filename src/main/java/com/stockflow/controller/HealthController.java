package com.stockflow.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/api/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> welcome() {
        String html = """
                <!DOCTYPE html>
                <html>
                <head>
                    <title>StockFlow - Inventory Management System</title>
                    <style>
                        body {
                            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                            max-width: 900px;
                            margin: 50px auto;
                            padding: 20px;
                            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                            color: #333;
                        }
                        .container {
                            background: white;
                            padding: 40px;
                            border-radius: 10px;
                            box-shadow: 0 10px 40px rgba(0,0,0,0.2);
                        }
                        h1 {
                            color: #667eea;
                            margin-top: 0;
                        }
                        .status {
                            display: inline-block;
                            padding: 5px 15px;
                            background: #10b981;
                            color: white;
                            border-radius: 20px;
                            font-weight: bold;
                            margin-left: 10px;
                        }
                        h2 {
                            color: #555;
                            border-bottom: 2px solid #667eea;
                            padding-bottom: 10px;
                            margin-top: 30px;
                        }
                        .endpoint {
                            background: #f8fafc;
                            padding: 15px;
                            margin: 10px 0;
                            border-left: 4px solid #667eea;
                            border-radius: 4px;
                        }
                        .method {
                            display: inline-block;
                            padding: 3px 10px;
                            border-radius: 3px;
                            font-weight: bold;
                            font-size: 12px;
                            margin-right: 10px;
                        }
                        .get { background: #3b82f6; color: white; }
                        .post { background: #10b981; color: white; }
                        .put { background: #f59e0b; color: white; }
                        .delete { background: #ef4444; color: white; }
                        code {
                            background: #1e293b;
                            color: #10b981;
                            padding: 2px 6px;
                            border-radius: 3px;
                            font-family: 'Courier New', monospace;
                        }
                        .credentials {
                            background: #fef3c7;
                            border: 1px solid #f59e0b;
                            padding: 15px;
                            border-radius: 5px;
                            margin: 20px 0;
                        }
                        .footer {
                            margin-top: 30px;
                            padding-top: 20px;
                            border-top: 1px solid #e5e7eb;
                            text-align: center;
                            color: #6b7280;
                        }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <h1>🏪 StockFlow API <span class="status">RUNNING</span></h1>
                        <p>Welcome to StockFlow - Your Inventory Management System</p>
                        
                        <div class="credentials">
                            <strong>🔐 Default Credentials:</strong><br>
                            Username: <code>owner</code><br>
                            Password: <code>password</code><br>
                            <small>Use HTTP Basic Auth for all protected endpoints</small>
                        </div>

                        <h2>📡 Available Endpoints</h2>
                        
                        <h3>Authentication</h3>
                        <div class="endpoint">
                            <span class="method post">POST</span>
                            <code>/api/auth/login</code> - Validate credentials
                        </div>
                        <div class="endpoint">
                            <span class="method get">GET</span>
                            <code>/api/health</code> - Health check
                        </div>

                        <h3>Products</h3>
                        <div class="endpoint">
                            <span class="method post">POST</span>
                            <code>/api/products</code> - Create product
                        </div>
                        <div class="endpoint">
                            <span class="method get">GET</span>
                            <code>/api/products</code> - List/search products
                        </div>
                        <div class="endpoint">
                            <span class="method get">GET</span>
                            <code>/api/products/{id}</code> - Get product by ID
                        </div>
                        <div class="endpoint">
                            <span class="method get">GET</span>
                            <code>/api/products/low-stock</code> - List low-stock products
                        </div>
                        <div class="endpoint">
                            <span class="method put">PUT</span>
                            <code>/api/products/{id}</code> - Update product
                        </div>
                        <div class="endpoint">
                            <span class="method put">PUT</span>
                            <code>/api/products/{id}/stock/add</code> - Add stock (restock)
                        </div>
                        <div class="endpoint">
                            <span class="method put">PUT</span>
                            <code>/api/products/{id}/stock/reduce</code> - Reduce stock
                        </div>
                        <div class="endpoint">
                            <span class="method delete">DELETE</span>
                            <code>/api/products/{id}</code> - Delete product
                        </div>

                        <h3>Suppliers</h3>
                        <div class="endpoint">
                            <span class="method post">POST</span>
                            <code>/api/suppliers</code> - Create supplier
                        </div>
                        <div class="endpoint">
                            <span class="method get">GET</span>
                            <code>/api/suppliers</code> - List all suppliers
                        </div>
                        <div class="endpoint">
                            <span class="method get">GET</span>
                            <code>/api/suppliers/{id}</code> - Get supplier with products
                        </div>

                        <h3>Sales</h3>
                        <div class="endpoint">
                            <span class="method post">POST</span>
                            <code>/api/sales</code> - Record a sale
                        </div>
                        <div class="endpoint">
                            <span class="method get">GET</span>
                            <code>/api/sales</code> - View sales history
                        </div>

                        <h3>Dashboard</h3>
                        <div class="endpoint">
                            <span class="method get">GET</span>
                            <code>/api/dashboard</code> - Get all metrics
                        </div>

                        <h2>🚀 Quick Start</h2>
                        <p>
                            1. Test the API: <a href="/api/health" target="_blank">GET /api/health</a><br>
                            2. Import the Postman collection: <code>StockFlow-Postman-Collection.json</code><br>
                            3. Check the documentation: <code>README.md</code>, <code>TESTING-GUIDE.md</code>
                        </p>

                        <div class="footer">
                            <p>StockFlow v1.0.0 | Built with Spring Boot 3.2.5 | Java 17</p>
                        </div>
                    </div>
                </body>
                </html>
                """;
        return ResponseEntity.ok(html);
    }
}
