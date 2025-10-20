import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import App from './components/App.jsx'
import AnimalGrid from './components/AnimalGrid.jsx'
import ApiTest from './components/ApiTest.jsx'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <App />
    <AnimalGrid />
    <ApiTest />
  </StrictMode>,
)
