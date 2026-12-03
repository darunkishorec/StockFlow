# StockFlow Frontend

Modern React frontend for the StockFlow Inventory Management System.

## Features

✨ **Beautiful UI** - Clean, modern design with smooth animations
🎨 **Responsive** - Works on desktop, tablet, and mobile
🔐 **Secure** - HTTP Basic Auth with JWT-ready architecture
📊 **Dashboard** - Real-time metrics and low-stock alerts
📦 **Products** - Full CRUD with stock management
🏢 **Suppliers** - Supplier management with product links
💰 **Sales** - Multi-item sale recording with history
🚀 **Fast** - Built with Vite for lightning-fast development

## Tech Stack

- **React 18** - UI library
- **Vite** - Build tool
- **React Router 6** - Routing
- **Axios** - HTTP client
- **React Icons** - Icon library
- **CSS3** - Styling (no frameworks needed!)

## Prerequisites

- Node.js 16+ and npm/yarn
- StockFlow backend running on http://localhost:8080

## Quick Start

### 1. Install Dependencies

```bash
cd frontend
npm install
```

### 2. Start Development Server

```bash
npm run dev
```

The app will start on **http://localhost:3000**

### 3. Login

Use the default credentials:
- **Username:** `owner`
- **Password:** `password`

## Project Structure

```
frontend/
├── src/
│   ├── components/          # Reusable components
│   │   ├── Layout.jsx       # Main layout with sidebar
│   │   ├── ProductModal.jsx # Product create/edit modal
│   │   ├── StockModal.jsx   # Stock adjustment modal
│   │   ├── SupplierModal.jsx # Supplier create modal
│   │   ├── SaleModal.jsx    # Sale recording modal
│   │   └── Modal.css        # Shared modal styles
│   │
│   ├── pages/               # Page components
│   │   ├── Login.jsx        # Login page
│   │   ├── Dashboard.jsx    # Dashboard with metrics
│   │   ├── Products.jsx     # Products management
│   │   ├── Suppliers.jsx    # Suppliers management
│   │   └── Sales.jsx        # Sales history
│   │
│   ├── services/            # API services
│   │   └── api.js           # Axios configuration & API calls
│   │
│   ├── App.jsx              # Main app component with routing
│   ├── main.jsx             # React entry point
│   └── index.css            # Global styles
│
├── index.html               # HTML template
├── vite.config.js           # Vite configuration
└── package.json             # Dependencies
```

## Available Scripts

### `npm run dev`
Starts the development server on http://localhost:3000

### `npm run build`
Builds the app for production to the `dist/` folder

### `npm run preview`
Preview the production build locally

## Features Guide

### Dashboard
- **Metrics Cards:** Total products, stock units, low-stock count, total revenue
- **Low Stock Alerts:** Visual alerts for products below threshold
- **Real-time Updates:** Data refreshes automatically

### Products Management
- **Create Product:** Add new products with supplier link
- **Edit Product:** Update product details
- **Delete Product:** Remove products
- **Search:** Search by name, SKU, or category
- **Stock Management:** Add or reduce stock with validation
- **Low Stock Indicator:** Visual warning for low-stock products

### Suppliers Management
- **Create Supplier:** Add new suppliers with contact info
- **View Details:** See supplier information and linked products
- **Product List:** View all products from a supplier

### Sales Management
- **Record Sale:** Multi-item sales with product selection
- **Stock Validation:** Prevents over-selling
- **Sales History:** View all past sales with details
- **Real-time Total:** Calculate total as you add items

## API Integration

The frontend communicates with the backend via `/api` proxy configured in `vite.config.js`:

```javascript
proxy: {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true,
  }
}
```

### Authentication
Uses HTTP Basic Auth. Credentials are stored in localStorage as base64:
- `stockflow_auth` - Base64 encoded credentials
- `stockflow_user` - Username

### API Endpoints Used
- `GET /api/dashboard` - Dashboard metrics
- `GET /api/products` - List products
- `POST /api/products` - Create product
- `PUT /api/products/:id` - Update product
- `DELETE /api/products/:id` - Delete product
- `PUT /api/products/:id/stock/add` - Add stock
- `PUT /api/products/:id/stock/reduce` - Reduce stock
- `GET /api/suppliers` - List suppliers
- `POST /api/suppliers` - Create supplier
- `GET /api/suppliers/:id` - Get supplier with products
- `GET /api/sales` - List sales
- `POST /api/sales` - Record sale

## Customization

### Colors
Edit `:root` variables in `src/index.css`:

```css
:root {
  --primary: #667eea;
  --primary-dark: #5568d3;
  --secondary: #764ba2;
  --success: #10b981;
  --warning: #f59e0b;
  --danger: #ef4444;
  /* ... */
}
```

### Logo
Update the logo in `src/components/Layout.jsx`:

```jsx
<h1 className="logo">🏪 YourBrand</h1>
```

## Building for Production

### 1. Build the App

```bash
npm run build
```

This creates an optimized production build in `dist/`.

### 2. Deploy Options

#### Option A: Serve with Node.js
```bash
npm install -g serve
serve -s dist -p 3000
```

#### Option B: Deploy to Netlify
```bash
# Install Netlify CLI
npm install -g netlify-cli

# Deploy
netlify deploy --prod --dir=dist
```

#### Option C: Deploy to Vercel
```bash
# Install Vercel CLI
npm install -g vercel

# Deploy
vercel --prod
```

#### Option D: Copy to Backend (Serve from Spring Boot)
```bash
# Build frontend
npm run build

# Copy to Spring Boot static resources
cp -r dist/* ../src/main/resources/static/
```

Then access at: http://localhost:8080

## Environment Variables

Create `.env` file for custom configuration:

```env
VITE_API_BASE_URL=http://localhost:8080
```

Use in code:
```javascript
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api';
```

## Troubleshooting

### Port 3000 already in use
Change port in `vite.config.js`:
```javascript
server: {
  port: 3001
}
```

### API calls failing
1. Ensure backend is running on http://localhost:8080
2. Check browser console for CORS errors
3. Verify credentials are correct

### White screen after build
1. Check console for errors
2. Ensure all routes are properly configured
3. Verify base path in `vite.config.js`

### Login not working
1. Verify backend is accessible
2. Check default credentials (owner/password)
3. Clear localStorage and try again

## Browser Support

- Chrome (last 2 versions)
- Firefox (last 2 versions)
- Safari (last 2 versions)
- Edge (last 2 versions)

## Contributing

1. Follow the existing code style
2. Use functional components with hooks
3. Keep components small and focused
4. Add comments for complex logic
5. Test on multiple browsers

## License

This project is part of StockFlow and follows the same license.

## Support

For issues or questions:
1. Check the backend API is running
2. Review browser console for errors
3. Check network tab for failed requests
4. Ensure you're using the correct credentials

---

**Built with ❤️ using React & Vite**
