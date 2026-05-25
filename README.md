# CorVault - Corda Trade Finance Platform

## Enterprise-Grade Blockchain-Based Trade Finance & Interbank Settlement Platform

A modern, production-ready React frontend for a sophisticated blockchain-based trade finance and interbank settlement system built on Corda. This platform enables secure, transparent, and efficient management of trade contracts, letters of credit, invoice financing, and cross-border settlements.

## 🎯 Features

### Core Functionality
- **Trade Finance Management** - Create, approve, and manage trade contracts
- **Letter of Credit (LoC)** - Full LoC workflow with multi-step approval process
- **Invoice Financing** - Upload and track invoice financing requests
- **Shipment Tracking** - Real-time shipment status and delivery tracking
- **Blockchain Monitor** - Monitor all Corda ledger transactions in real-time
- **Fraud Detection** - AI-powered fraud detection and risk analysis
- **Interbank Settlement** - Multi-bank settlement coordination and approval workflows
- **Audit Logs** - Immutable activity history and transaction traceability
- **User Management** - Enterprise user and role management (Admin)

### Technical Highlights
- **Modern Tech Stack** - React 18 + Vite + Tailwind CSS
- **Responsive Design** - Mobile, tablet, and desktop optimized
- **Dark Mode** - Professional dark theme with glassmorphism UI elements
- **Smooth Animations** - Framer Motion for elegant transitions
- **Enterprise Components** - Reusable, scalable component library
- **Type-Safe** - Ready for TypeScript migration
- **API Integration** - Axios with mock service layer
- **State Management** - React Context API for authentication
- **Protected Routes** - Role-based access control

## 📋 Project Structure

```
src/
├── components/
│   ├── UI/                    # Reusable UI components
│   ├── Layout/                # Sidebar, navbar, layout
│   └── ProtectedRoute.jsx     # Route guards
├── pages/
│   ├── Login.jsx              # Authentication
│   ├── Dashboard.jsx          # Main dashboard
│   ├── Trade/                 # Trade finance pages
│   ├── LOC/                   # Letter of Credit
│   ├── Blockchain/            # Blockchain monitor
│   ├── Fraud/                 # Fraud detection
│   ├── Shipment/              # Shipment tracking
│   ├── AuditLogs.jsx          # Audit logs
│   ├── Placeholders.jsx       # Placeholder pages
│   └── ErrorPages.jsx         # 404, 403 pages
├── context/
│   └── AuthContext.jsx        # Authentication state
├── services/
│   └── api.js                 # API service layer
├── hooks/
│   └── useCustom.js           # Custom React hooks
├── utils/
│   └── helpers.js             # Utility functions
├── data/
│   └── mockData.js            # Mock data
├── assets/                    # Static assets
├── App.jsx                    # Main app component
├── index.css                  # Global styles
└── main.jsx                   # Entry point
```

## 🚀 Getting Started

### Prerequisites
- Node.js 16+ or 18+
- npm or yarn

### Installation

1. **Clone/Navigate to project**
```bash
cd e:\blockchain-project
```

2. **Install dependencies**
```bash
npm install
```

3. **Start development server**
```bash
npm run dev
```

The application will open automatically at `http://localhost:3000`

### Build for Production

```bash
npm run build
npm run preview
```

## 🔐 Default Login Credentials

Use these credentials to explore the platform:

- **Email:** john@hsbc.com
- **Password:** password123
- **Role:** Select any role to explore different user perspectives:
  - Importer
  - Exporter
  - Bank Officer
  - Shipping Agency
  - Admin

## 📱 Pages & Features

### 1. Dashboard
- Real-time statistics and KPIs
- Transaction volume charts
- Trade categories breakdown
- Settlement trends analysis
- Fraud detection trends
- Recent activities feed
- Blockchain transaction monitor

### 2. Trade Finance
- List all trade contracts with filtering
- Create multi-step trade contracts
- Edit existing contracts
- Approve/reject trades
- Progress tracking

### 3. Letter of Credit
- View all letters of credit
- Create new LoC
- Approval workflow visualization
- Timeline tracking
- Digital signature status

### 4. Invoice Financing
- Upload invoices
- Request financing
- OCR-ready UI placeholders
- Financing status tracking

### 5. Shipment Tracking
- Real-time shipment monitoring
- Interactive timeline
- Current location display
- Delivery progress tracking
- Shipping agency approvals

### 6. Blockchain Monitor (Terminal-Style)
- View all Corda transactions
- Transaction details and expansion
- Hash viewing with copy functionality
- Notary validation status
- Flow ID and contract type tracking
- Status filtering and sorting

### 7. Fraud Detection
- Risk score visualization
- Alert management
- Investigation workflow
- Severity levels (Critical, High, Medium, Low)
- Risk distribution charts
- Alert investigation and resolution

### 8. Settlement Management
- Multi-bank approval workflows
- Settlement status tracking
- Payment release tracking
- Smart contract execution status

### 9. Audit Logs
- Immutable activity history
- Advanced filtering
- Search functionality
- Export to CSV
- User activity tracking
- Entity-level traceability

### 10. User Management (Admin)
- Create/manage users
- Role assignment
- Activate/deactivate accounts
- Permission matrix
- Institution management

## 🎨 Design System

### Color Palette
- **Primary Brand:** Indigo (#6366f1)
- **Success:** Green (#22c55e)
- **Warning:** Amber (#eab308)
- **Danger:** Red (#ef4444)
- **Background:** Slate-950 (#030712)
- **Surfaces:** Slate-900, Slate-800

### Typography
- **Font Family:** Inter (sans-serif), JetBrains Mono (monospace)
- **Headings:** Bold weights (600-800)
- **Body:** Regular (400) and medium (500)

### Components
- Rounded cards with soft shadows
- Glassmorphism effects
- Smooth hover transitions
- Status-based color coding
- Professional badges and chips
- Interactive data tables
- Charts using Recharts
- Modal dialogs
- Toast notifications

## 🔌 API Integration

The application uses a mock API layer (`src/services/api.js`) that simulates real API calls with appropriate delays. When connecting to a real backend:

1. Update API endpoints in `api.js`
2. Remove the artificial delays
3. Handle real error responses
4. Implement proper authentication tokens

### Available Services
- `dashboardService` - Dashboard analytics
- `tradeService` - Trade contracts
- `locService` - Letters of credit
- `invoiceService` - Invoice financing
- `shipmentService` - Shipment tracking
- `blockchainService` - Blockchain transactions
- `fraudService` - Fraud detection
- `settlementService` - Settlement management
- `userService` - User management
- `auditService` - Audit logs
- `profileService` - User profile

## 🔑 Key Features

### Authentication
- JWT-ready authentication system
- Role-based access control
- Protected routes
- Guest redirects
- Session persistence

### Forms
- Multi-step form components
- Real-time validation
- File upload UI
- Smart error handling
- Progress indication

### Data Visualization
- Area charts for trends
- Bar charts for comparisons
- Pie charts for distributions
- Line charts for time series
- Timeline components
- Progress bars

### Performance
- Lazy loading ready
- Component memoization
- Optimized re-renders
- Efficient data fetching
- Asset optimization

## 📦 Dependencies

### Core
- **react** - UI library
- **react-router-dom** - Routing
- **axios** - HTTP client
- **framer-motion** - Animations
- **recharts** - Data visualization
- **lucide-react** - Icons
- **date-fns** - Date utilities
- **classnames** - Class management

### Development
- **vite** - Build tool
- **tailwindcss** - CSS framework
- **postcss** - CSS processing
- **autoprefixer** - Vendor prefixes

## 🛠️ Development

### Available Scripts

```bash
# Start development server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview

# Lint code
npm run lint
```

### Environment Variables

Create `.env.local` for environment-specific configurations:

```env
VITE_API_BASE_URL=https://api.cordatradefinance.com
VITE_ENV=development
```

## 📝 Code Examples

### Creating a Protected Route
```jsx
<Route
  path="/dashboard"
  element={
    <ProtectedRoute>
      <Dashboard />
    </ProtectedRoute>
  }
/>
```

### Using Custom Hooks
```jsx
const { data, loading, error, execute } = useAsync(() => tradeService.getTrades())
```

### API Service Call
```jsx
const result = await tradeService.createTrade({
  importer: 'Company A',
  exporter: 'Company B',
  shipmentValue: '450000',
  // ... other fields
})
```

## 🔐 Security Considerations

- JWT token validation
- CSRF protection ready
- Secure headers configuration
- Input validation
- Rate limiting ready
- Audit logging
- Role-based access control

## 🚢 Deployment

### Vercel
```bash
npm install -g vercel
vercel
```

### Netlify
```bash
npm install -g netlify-cli
netlify deploy --prod --dir=dist
```

### Docker
```dockerfile
FROM node:18-alpine
WORKDIR /app
COPY package*.json ./
RUN npm ci --only=production
COPY dist ./dist
EXPOSE 3000
CMD ["npm", "run", "preview"]
```

## 📚 Backend Integration

This frontend is designed to work with a Corda-based backend. Key integration points:

1. **Authentication Endpoints**
   - POST `/auth/login`
   - POST `/auth/register`
   - POST `/auth/logout`

2. **Trade Finance API**
   - GET `/api/trades`
   - POST `/api/trades`
   - PUT `/api/trades/{id}`
   - POST `/api/trades/{id}/approve`

3. **Blockchain API**
   - GET `/api/blockchain/transactions`
   - GET `/api/blockchain/transactions/{hash}`

4. **Other Endpoints**
   - All services in `src/services/api.js`

## 🐛 Troubleshooting

### Port Already in Use
```bash
# Use a different port
npm run dev -- --port 3001
```

### Clear Cache
```bash
rm -rf node_modules
npm install
npm run dev
```

### Build Issues
```bash
npm run build --debug
```

## 📄 License

This project is provided as a template for blockchain-based trade finance platforms.

## 🤝 Contributing

This is a template project. Customize and extend as needed for your use case.

## 📞 Support

For questions or issues, refer to the inline code comments and component documentation.

---

**Built with ❤️ for enterprise blockchain applications**

Corda Trade Finance Platform v1.0.0
