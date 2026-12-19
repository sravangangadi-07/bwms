import { createRoot } from 'react-dom/client';
import App from './App';
import './styles.css';
import './theme.css';
document.documentElement.dataset.theme = localStorage.getItem('theme') === 'dark' ? 'dark' : 'light';
createRoot(document.getElementById('root')).render(<App />);
