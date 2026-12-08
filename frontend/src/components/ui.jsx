import { ClipboardList } from 'lucide-react'
import { Link } from 'react-router-dom'

export function Button({ children, variant = 'primary', ...props }) {
  return <button className={`button button-${variant}`} {...props}>{children}</button>
}

export function Notice({ children, tone = 'error' }) {
  return <div className={`notice notice-${tone}`} role="alert">{children}</div>
}

export function Empty({ text, action, label }) {
  return <div className="empty">
    <ClipboardList size={27} />
    <p>{text}</p>
    {action && <Link to={action}>{label} →</Link>}
  </div>
}
