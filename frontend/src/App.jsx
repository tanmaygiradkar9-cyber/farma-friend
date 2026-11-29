// import { Route, Routes } from 'react-router-dom'
// import Layout from './components/Layout'
// import Addresses from './pages/Addresses'
// import Cart from './pages/Cart'
// import Checkout from './pages/Checkout'
// import Home from './pages/Home'
// import Login from './pages/Login'
// import OrderDetail from './pages/OrderDetail'
// import Orders from './pages/Orders'
// import Pay from './pages/Pay'
// import ProductDetail from './pages/ProductDetail'
// import Register from './pages/Register'
// import ProtectedRoute from './routes/ProtectedRoute'

// const buyerOnly = (page) => <ProtectedRoute roles={['BUYER']}>{page}</ProtectedRoute>

// export default function App() {
//   return (
//     <Routes>
//       <Route element={<Layout />}>
//         <Route index element={<Home />} />
//         <Route path="products/:id" element={<ProductDetail />} />
//         <Route path="login" element={<Login />} />
//         <Route path="register" element={<Register />} />

//         <Route path="cart" element={buyerOnly(<Cart />)} />
//         <Route path="addresses" element={buyerOnly(<Addresses />)} />
//         <Route path="checkout" element={buyerOnly(<Checkout />)} />
//         <Route path="pay/:checkoutId" element={buyerOnly(<Pay />)} />
//         <Route path="orders" element={buyerOnly(<Orders />)} />
//         <Route path="orders/:id" element={buyerOnly(<OrderDetail />)} />

//         <Route path="*" element={<p className="py-20 text-center text-slate-500">Page not found</p>} />
//       </Route>
//     </Routes>
//   )
// }

import { Link, Route, Routes } from 'react-router-dom'
import Layout from './components/Layout'
import Addresses from './pages/Addresses'
import Admin from './pages/Admin'
import BuyerPreBookings from './pages/BuyerPreBookings'
import Cart from './pages/Cart'
import Checkout from './pages/Checkout'
import FarmerDashboard from './pages/farmer/FarmerDashboard'
import FarmerOrders from './pages/farmer/FarmerOrders'
import FarmerPreBookings from './pages/farmer/FarmerPreBookings'
import FarmerProducts from './pages/farmer/FarmerProducts'
import ProductForm from './pages/farmer/ProductForm'
import Home from './pages/Home'
import Login from './pages/Login'
import Notifications from './pages/Notifications'
import OrderDetail from './pages/OrderDetail'
import Orders from './pages/Orders'
import Pay from './pages/Pay'
import ProductDetail from './pages/ProductDetail'
import Profile from './pages/Profile'
import Register from './pages/Register'
import ProtectedRoute from './routes/ProtectedRoute'

const only = (role, page) => <ProtectedRoute roles={[role]}>{page}</ProtectedRoute>
const anyUser = (page) => <ProtectedRoute>{page}</ProtectedRoute>

function NotFound() {
  return (
    <div className="py-24 text-center">
      <p className="text-6xl font-bold text-brand-600">404</p>
      <p className="mt-2 text-slate-500">This page does not exist.</p>
      <Link to="/" className="mt-4 inline-block font-medium text-brand-700">
        Back to the marketplace
      </Link>
    </div>
  )
}

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<Home />} />
        <Route path="products/:id" element={<ProductDetail />} />
        <Route path="login" element={<Login />} />
        <Route path="register" element={<Register />} />

        <Route path="profile" element={anyUser(<Profile />)} />
        <Route path="notifications" element={anyUser(<Notifications />)} />

        <Route path="cart" element={only('BUYER', <Cart />)} />
        <Route path="addresses" element={only('BUYER', <Addresses />)} />
        <Route path="checkout" element={only('BUYER', <Checkout />)} />
        <Route path="pay/:checkoutId" element={only('BUYER', <Pay />)} />
        <Route path="orders" element={only('BUYER', <Orders />)} />
        <Route path="orders/:id" element={only('BUYER', <OrderDetail />)} />
        <Route path="prebookings" element={only('BUYER', <BuyerPreBookings />)} />

        <Route path="farmer" element={only('FARMER', <FarmerDashboard />)} />
        <Route path="farmer/products" element={only('FARMER', <FarmerProducts />)} />
        <Route path="farmer/products/new" element={only('FARMER', <ProductForm />)} />
        <Route path="farmer/products/:id/edit" element={only('FARMER', <ProductForm />)} />
        <Route path="farmer/orders" element={only('FARMER', <FarmerOrders />)} />
        <Route path="farmer/prebookings" element={only('FARMER', <FarmerPreBookings />)} />

        <Route path="admin" element={only('ADMIN', <Admin />)} />

        <Route path="*" element={<NotFound />} />
      </Route>
    </Routes>
  )
}