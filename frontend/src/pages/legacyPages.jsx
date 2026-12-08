import { Routes, Route, Navigate, Link, NavLink, useNavigate, useLocation, useParams } from 'react-router-dom'
import { Award, BarChart3, ClipboardList, Download, Home, LogIn, LogOut, Menu, Printer, Search, ShieldCheck, UserRound, X } from 'lucide-react'
import { useEffect, useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { apiError, default as client } from '../api/client'
import { applicationApi, authApi, certificateApi, validationApi } from '../api/services'
import { Button, Empty, Notice } from '../components/ui'

const formatDate = (value) => value ? new Date(value).toLocaleDateString() : '—'
const statusClass = (value) => `status status-${String(value || 'unknown').toLowerCase()}`

export function Shell({ children }) {
  const { user, logout, isAdmin } = useAuth()
  const [open, setOpen] = useState(false)
  const navigate = useNavigate()
  const location = useLocation()
  const links = [
    { to: '/dashboard', label: 'Dashboard', icon: Home },
    { to: '/applications', label: 'Applications', icon: ClipboardList },
    { to: '/certificates', label: 'Certificates', icon: Award },
    { to: '/verify', label: 'Verify certificate', icon: ShieldCheck },
    { to: '/profile', label: 'My profile', icon: UserRound }
  ]
  if (isAdmin) links.splice(1, 0, { to: '/admin', label: 'Admin overview', icon: BarChart3 })

  function signOut() {
    logout()
    navigate('/')
  }

  return <div className="app-shell">
    <aside className={`sidebar ${open ? 'sidebar-open' : ''}`}>
      <div className="brand"><span className="brand-mark"><ShieldCheck size={21} /></span><span>Certi<span>Vexa</span></span></div>
      <div className="sidebar-user"><div className="avatar">{user?.name?.[0] || 'U'}</div><div><strong>{user?.name || 'Account'}</strong><small>{user?.role || 'USER'}</small></div></div>
      <nav className="side-nav">
        <small className="nav-label">Workspace</small>
        {links.map(({ to, label, icon: Icon }) => <NavLink key={to} to={to} onClick={() => setOpen(false)} className={({ isActive }) => isActive ? 'active' : ''}><Icon size={18} />{label}</NavLink>)}
      </nav>
      <button className="logout-link" onClick={signOut}><LogOut size={18} />Sign out</button>
    </aside>
    {open && <button className="mobile-backdrop" aria-label="Close menu" onClick={() => setOpen(false)} />}
    <main className="main-content">
      <header className="topbar"><button className="menu-button" onClick={() => setOpen(!open)} aria-label="Toggle menu">{open ? <X /> : <Menu />}</button><div><small className="eyebrow">CertiVexa workspace</small><h1>{location.pathname === '/dashboard' ? 'Dashboard' : links.find((link) => location.pathname.startsWith(link.to))?.label || 'Workspace'}</h1></div><div className="topbar-actions"><Link className="icon-link" to="/verify"><Search size={18} /></Link><button className="profile-chip" onClick={() => navigate('/profile')}><span className="avatar avatar-small">{user?.name?.[0] || 'U'}</span><span>{user?.name}</span></button></div></header>
      {children}
    </main>
  </div>
}

export function PublicNav() {
  return <header className="public-nav"><Link to="/" className="brand"><span className="brand-mark"><ShieldCheck size={21} /></span><span>Certi<span>Vexa</span></span></Link><nav><a href="#features">Features</a><a href="#workflow">How it works</a><Link to="/verify">Verify certificate</Link><Link to="/login" className="nav-login">Sign in</Link><Link to="/register" className="button button-primary button-small">Get started</Link></nav></header>
}

export function Landing() {
  return <div className="landing"><PublicNav /><section className="hero"><div className="hero-copy"><div className="pill"><span />Secure by design</div><h1>Secure digital certificates.<br /><em>Trusted verification.</em></h1><p>CertiVexa simplifies certificate applications, secure certificate issuance, and digital verification through a microservices-based platform.</p><div className="hero-actions"><Link to="/register" className="button button-primary">Get started <span>→</span></Link><Link to="/verify" className="button button-ghost">Verify a certificate</Link></div><div className="hero-trust"><ShieldCheck size={17} /> Protected by JWT authentication and digital signatures</div></div><div className="hero-visual"><div className="orbit orbit-one" /><div className="orbit orbit-two" /><div className="certificate-preview"><div className="certificate-top"><span className="certificate-seal"><Award size={28} /></span><small>CERTIFICATE OF ACHIEVEMENT</small></div><h3>Digital Certification</h3><div className="certificate-line" /><p>Issued securely through CertiVexa</p><div className="certificate-footer"><span>SHA-256 verified</span><ShieldCheck size={18} /></div></div></div></section><section id="features" className="section"><div className="section-heading"><span className="eyebrow">One trusted platform</span><h2>Everything needed to manage digital credentials.</h2><p>From application to verification, each step is backed by dedicated services and secure validation.</p></div><div className="feature-grid">{[['01','Secure authentication','JWT-based access with role-aware experiences.'],['02','Application management','Submit and track certificate applications in one place.'],['03','Digital integrity','SHA-256 hashing and RSA signature validation.'],['04','Microservice architecture','Independent services connected through discovery and a gateway.']].map(([n,t,d]) => <article className="feature-card" key={n}><span className="feature-number">{n}</span><h3>{t}</h3><p>{d}</p></article>)}</div></section><section id="workflow" className="workflow section"><div className="section-heading"><span className="eyebrow">The journey</span><h2>From application to confidence.</h2></div><div className="workflow-row">{['Register','Apply','Review','Issue','Verify'].map((step, index) => <div className="workflow-step" key={step}><span>{index + 1}</span><strong>{step}</strong>{index < 4 && <i>→</i>}</div>)}</div></section><footer className="public-footer"><div className="brand"><span className="brand-mark"><ShieldCheck size={18} /></span>CertiVexa</div><span>Secure digital certification management</span></footer></div>
}

export function AuthLayout({ title, subtitle, children }) {
  return <div className="auth-page"><div className="auth-aside"><Link to="/" className="brand"><span className="brand-mark"><ShieldCheck size={21} /></span>Certi<span>Vexa</span></Link><div><span className="eyebrow">Digital trust, simplified</span><h1>Credentials that<br /><em>stand up to scrutiny.</em></h1><p>Apply, manage, and verify certificates with confidence.</p></div><small>© 2026 CertiVexa</small></div><div className="auth-panel"><Link to="/" className="mobile-brand brand"><span className="brand-mark"><ShieldCheck size={21} /></span>Certi<span>Vexa</span></Link><div className="auth-card"><span className="eyebrow">{title === 'Welcome back' ? 'Sign in' : 'Create account'}</span><h2>{title}</h2><p className="muted">{subtitle}</p>{children}</div></div></div>
}

export function Login() {
  const { login } = useAuth(); const navigate = useNavigate()
  const [form, setForm] = useState({ email: '', password: '' }); const [error, setError] = useState(''); const [busy, setBusy] = useState(false)
  async function submit(event) { event.preventDefault(); setError(''); setBusy(true); try { await login(form.email, form.password); navigate('/dashboard') } catch (e) { setError(apiError(e)) } finally { setBusy(false) } }
  return <AuthLayout title="Welcome back" subtitle="Sign in to continue to your secure workspace."><form onSubmit={submit} className="form-stack">{error && <Notice>{error}</Notice>}<label>Email address<input type="email" autoComplete="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} placeholder="you@university.edu" /></label><label>Password<input type="password" autoComplete="current-password" required value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} placeholder="Enter your password" /></label><Button disabled={busy}>{busy ? 'Signing in…' : 'Sign in'} <span>→</span></Button><p className="form-footer">New to CertiVexa? <Link to="/register">Create an account</Link></p></form></AuthLayout>
}

export function Register() {
  const { register } = useAuth(); const navigate = useNavigate()
  const [form, setForm] = useState({ name: '', email: '', password: '', phoneNumber: '' }); const [error, setError] = useState(''); const [busy, setBusy] = useState(false); const [done, setDone] = useState(false)
  async function submit(event) { event.preventDefault(); setError(''); setBusy(true); try { await register(form); setDone(true); setTimeout(() => navigate('/login'), 900) } catch (e) { setError(apiError(e)) } finally { setBusy(false) } }
  return <AuthLayout title="Create your account" subtitle="Start managing your digital credentials today."><form onSubmit={submit} className="form-stack">{error && <Notice>{error}</Notice>}{done && <Notice tone="success">Account created. Redirecting to sign in…</Notice>}<label>Full name<input autoComplete="name" required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} placeholder="Your full name" /></label><label>Email address<input type="email" autoComplete="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} placeholder="you@university.edu" /></label><label>Phone number <small>(optional)</small><input autoComplete="tel" inputMode="numeric" pattern="[6-9][0-9]{9}" value={form.phoneNumber} onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })} placeholder="10-digit number" /></label><label>Password<input type="password" autoComplete="new-password" minLength="6" required value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} placeholder="Create a password" /></label><Button disabled={busy || done}>{busy ? 'Creating account…' : 'Create account'} <span>→</span></Button><p className="form-footer">Already registered? <Link to="/login">Sign in</Link></p></form></AuthLayout>
}

export function Protected({ children, admin = false }) {
  const { isAuthenticated, isAdmin } = useAuth()
  if (!isAuthenticated) return <Navigate to="/login" replace />
  if (admin && !isAdmin) return <Navigate to="/unauthorized" replace />
  return children
}

export function Dashboard() {
  const { user } = useAuth(); const [apps, setApps] = useState(null); const [certs, setCerts] = useState(null); const [error, setError] = useState('')
  const load = async () => { try { const [a, c] = await Promise.all([applicationApi.listByUser(user.userId), certificateApi.listByUser(user.userId)]); setApps(a.data); setCerts(c.data) } catch (e) { setError(apiError(e)) } }
  useEffect(() => { load() }, [user.userId])
  const list = apps || []; const certificates = certs || []
  return <section className="page"><div className="page-intro"><div><span className="eyebrow">Overview</span><h2>Good morning, {user.name.split(' ')[0]}.</h2><p className="muted">Here’s the latest activity across your credentials.</p></div><Link to="/applications/new" className="button button-primary">Submit application <span>→</span></Link></div>{error && <Notice>{error}</Notice>}<div className="stat-grid"><div className="stat-card"><span className="stat-icon blue"><ClipboardList size={19} /></span><small>Total applications</small><strong>{apps ? list.length : '—'}</strong><span className="stat-caption">Your submissions</span></div><div className="stat-card"><span className="stat-icon amber"><ClipboardList size={19} /></span><small>Pending review</small><strong>{apps ? list.filter((a) => a.status === 'PENDING').length : '—'}</strong><span className="stat-caption">Awaiting decision</span></div><div className="stat-card"><span className="stat-icon green"><Award size={19} /></span><small>Certificates</small><strong>{certs ? certificates.length : '—'}</strong><span className="stat-caption">Issued to you</span></div><div className="stat-card"><span className="stat-icon purple"><ShieldCheck size={19} /></span><small>Active credentials</small><strong>{certs ? certificates.filter((c) => c.status === 'ACTIVE').length : '—'}</strong><span className="stat-caption">Currently valid</span></div></div><div className="content-grid"><div className="panel"><div className="panel-heading"><div><span className="eyebrow">Recent activity</span><h3>Applications</h3></div><Link to="/applications">View all →</Link></div>{apps === null ? <p className="muted">Loading applications…</p> : list.length === 0 ? <Empty text="No applications found." action="/applications/new" label="Submit your first application" /> : <div className="table-wrap"><table><thead><tr><th>Course</th><th>Date</th><th>Status</th></tr></thead><tbody>{list.slice(0, 5).map((a) => <tr key={a.applicationId}><td><Link to={`/applications/${a.applicationId}`}>{a.courseName}</Link><small>{a.applicationId}</small></td><td>{formatDate(a.applicationDate)}</td><td><span className={statusClass(a.status)}>{a.status}</span></td></tr>)}</tbody></table></div>}</div><div className="panel quick-panel"><span className="eyebrow">Quick actions</span><h3>What would you like to do?</h3><Link to="/applications/new"><ClipboardList size={18} /><span><strong>Submit application</strong><small>Start a new certificate request</small></span><b>→</b></Link><Link to="/certificates"><Award size={18} /><span><strong>View certificates</strong><small>Review your issued credentials</small></span><b>→</b></Link><Link to="/verify"><ShieldCheck size={18} /><span><strong>Verify a certificate</strong><small>Check a credential's authenticity</small></span><b>→</b></Link></div></div></section>
}

export function Applications() {
  const { user, isAdmin } = useAuth(); const [items, setItems] = useState(null); const [error, setError] = useState(''); const [filter, setFilter] = useState('ALL')
  const load = async () => { try { const response = isAdmin ? await applicationApi.listAll() : await applicationApi.listByUser(user.userId); setItems(response.data) } catch (e) { setError(apiError(e)) } }
  useEffect(() => { load() }, [isAdmin, user.userId])
  const filtered = (items || []).filter((item) => filter === 'ALL' || item.status === filter)
  return <section className="page"><div className="page-intro"><div><span className="eyebrow">{isAdmin ? 'Administration' : 'Workspace'}</span><h2>{isAdmin ? 'All applications' : 'My applications'}</h2><p className="muted">Track application progress and review status updates.</p></div>{!isAdmin && <Link to="/applications/new" className="button button-primary">New application <span>→</span></Link>}</div>{error && <Notice>{error}</Notice>}<div className="panel"><div className="toolbar"><div className="filter-tabs">{['ALL', 'PENDING', 'APPROVED', 'REJECTED'].map((value) => <button className={filter === value ? 'selected' : ''} onClick={() => setFilter(value)} key={value}>{value === 'ALL' ? 'All' : value}</button>)}</div></div>{items === null ? <p className="muted">Loading applications…</p> : filtered.length === 0 ? <Empty text="No applications match this filter." /> : <div className="table-wrap"><table><thead><tr><th>Application</th>{isAdmin && <th>User ID</th>}<th>Course</th><th>Submitted</th><th>Status</th></tr></thead><tbody>{filtered.map((a) => <tr key={a.applicationId}><td><Link to={`/applications/${a.applicationId}`}>{a.applicationId}</Link></td>{isAdmin && <td>{a.userId}</td>}<td>{a.courseName}</td><td>{formatDate(a.applicationDate)}</td><td><span className={statusClass(a.status)}>{a.status}</span></td></tr>)}</tbody></table></div>}</div></section>
}

export function SubmitApplication() {
  const { user } = useAuth(); const navigate = useNavigate(); const [courseName, setCourseName] = useState(''); const [error, setError] = useState(''); const [busy, setBusy] = useState(false)
  async function submit(e) { e.preventDefault(); setBusy(true); setError(''); try { await applicationApi.create({ userId: user.userId, courseName }); navigate('/applications') } catch (err) { setError(apiError(err)) } finally { setBusy(false) } }
  return <section className="page narrow-page"><Link to="/applications" className="back-link">← Back to applications</Link><div className="page-intro"><div><span className="eyebrow">New request</span><h2>Submit an application</h2><p className="muted">Tell us which course or certification you are applying for.</p></div></div><div className="panel form-panel"><form onSubmit={submit} className="form-stack">{error && <Notice>{error}</Notice>}<label>Course name<input required maxLength="255" value={courseName} onChange={(e) => setCourseName(e.target.value)} placeholder="e.g. Advanced Java Programming" /></label><div className="form-note"><ShieldCheck size={17} /><span>Your application will be associated with your authenticated account ({user.email}).</span></div><Button disabled={busy}>{busy ? 'Submitting…' : 'Submit application'} <span>→</span></Button></form></div></section>
}

export function Certificates() {
  const { user, isAdmin } = useAuth()
  const navigate = useNavigate()
  const [items, setItems] = useState(null)
  const [error, setError] = useState('')
  const [certificateId, setCertificateId] = useState('')
  const [searchBusy, setSearchBusy] = useState(false)

  useEffect(() => {
    (async () => {
      try {
        const response = isAdmin ? await certificateApi.listAll() : await certificateApi.listByUser(user.userId)
        setItems(response.data)
      } catch (e) {
        setError(apiError(e))
      }
    })()
  }, [isAdmin, user.userId])

  async function findCertificate(event) {
    event.preventDefault()
    const id = certificateId.trim()
    if (!id) return

    setSearchBusy(true)
    setError('')
    try {
      const response = await certificateApi.get(id)
      navigate(`/certificates/${response.data.certificateId}`)
    } catch (e) {
      setError(apiError(e))
    } finally {
      setSearchBusy(false)
    }
  }

  return <section className="page">
    <div className="page-intro">
      <div><span className="eyebrow">Your credentials</span><h2>{isAdmin ? 'All certificates' : 'My certificates'}</h2><p className="muted">Certificates issued and secured through CertiVexa.</p></div>
      <Link to="/verify" className="button button-secondary"><ShieldCheck size={17} /> Verify a certificate</Link>
    </div>
    <div className="panel certificate-search-panel">
      <form onSubmit={findCertificate} className="certificate-search-form">
        <label htmlFor="certificate-search-id">Find a certificate by ID</label>
        <div className="certificate-search-controls">
          <input id="certificate-search-id" value={certificateId} onChange={(event) => setCertificateId(event.target.value)} placeholder="Paste the certificate UUID" aria-describedby="certificate-search-help" />
          <Button disabled={searchBusy || !certificateId.trim()}>{searchBusy ? 'Finding…' : 'Find certificate'} <Search size={16} /></Button>
        </div>
        <p id="certificate-search-help" className="form-help">Open the certificate document using its unique certificate ID.</p>
      </form>
    </div>
    {error && <Notice>{error}</Notice>}
    <div className="certificate-grid">{items === null ? <p className="muted">Loading certificates…</p> : items.length === 0 ? <div className="panel"><Empty text="No certificates found." /></div> : items.map((certificate) => <Link className="certificate-card" to={`/certificates/${certificate.certificateId}`} key={certificate.certificateId}><div className="certificate-card-top"><span className="certificate-seal"><Award size={22} /></span><span className={statusClass(certificate.status)}>{certificate.status}</span></div><span className="eyebrow">Certificate</span><h3>{certificate.courseName}</h3><p>{certificate.certificateId}</p><div className="certificate-dates"><span><small>Issued</small>{formatDate(certificate.issueDate)}</span><span><small>Expires</small>{formatDate(certificate.expiryDate)}</span></div><div className="certificate-card-footer">View details <span>→</span></div></Link>)}</div>
  </section>
}

export function Verify() {
  const [certificateId, setCertificateId] = useState('')
  const [result, setResult] = useState(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function submit(e) {
    e.preventDefault()
    setBusy(true)
    setError('')
    setResult(null)

    try {
      const { data: certificate } = await certificateApi.getValidationData(certificateId.trim())
      const { data } = await validationApi.verify({
        certificateId: certificate.certificateId,
        userId: certificate.userId,
        courseName: certificate.courseName,
        issueDate: certificate.issueDate,
        expiryDate: certificate.expiryDate,
        certificateHash: certificate.certificateHash,
        digitalSignature: certificate.digitalSignature
      })
      setResult(data)
    } catch (err) {
      setError(apiError(err))
    } finally {
      setBusy(false)
    }
  }

  return <section className="page verify-page">
    <div className="page-intro">
      <div>
        <span className="eyebrow">Trust center</span>
        <h2>Verify a certificate</h2>
        <p className="muted">Enter the certificate ID. CertiVexa securely retrieves the certificate details and verifies its hash, signature, and status for you.</p>
      </div>
    </div>
    <div className="verify-layout">
      <div className="panel form-panel">
        <form onSubmit={submit} className="form-stack">
          {error && <Notice>{error}</Notice>}
          <label>
            Certificate ID
            <input
              required
              value={certificateId}
              onChange={(e) => setCertificateId(e.target.value)}
              placeholder="Paste the certificate UUID"
              aria-describedby="certificate-id-help"
            />
          </label>
          <p id="certificate-id-help" className="form-help">You do not need to enter the user, course, dates, hash, or signature manually.</p>
          <Button disabled={busy}>{busy ? 'Checking certificate…' : 'Verify certificate'} <span>→</span></Button>
        </form>
      </div>
      <div className="verification-card">
        {result ? <><div className={`result-icon ${result.validationResult === 'VALID' ? 'valid' : 'invalid'}`}><ShieldCheck size={32} /></div><span className="eyebrow">Verification result</span><h3>{result.validationResult === 'VALID' ? 'Certificate verified' : 'Certificate could not be verified'}</h3><p>{result.message || 'The result below was returned by ValidationService.'}</p><div className="result-list"><Result label="Hash integrity" value={result.hashValid} /><Result label="Digital signature" value={result.signatureValid} /><Result label="Certificate status" value={result.statusValid} /></div></> : <><div className="verify-placeholder"><Search size={27} /></div><h3>Verification details</h3><p>Enter a certificate ID to receive an authoritative result from the validation service.</p></>}
      </div>
    </div>
  </section>
}

function Result({ label, value }) { return <div><span>{label}</span><strong className={value ? 'text-success' : 'text-danger'}>{value === true ? 'Passed' : value === false ? 'Failed' : 'Unavailable'}</strong></div> }

export function Profile() {
  const { user } = useAuth(); const [form, setForm] = useState({ name: user.name || '', email: user.email || '', phoneNumber: user.phoneNumber || '' }); const [message, setMessage] = useState(''); const [error, setError] = useState(''); const [busy, setBusy] = useState(false)
  async function submit(e) { e.preventDefault(); setBusy(true); setError(''); setMessage(''); try { await client.put(`/certivexa/users/update/${user.userId}`, form); setMessage('Profile updated. Sign in again to refresh session details.') } catch (err) { setError(apiError(err)) } finally { setBusy(false) } }
  return <section className="page narrow-page"><div className="page-intro"><div><span className="eyebrow">Account</span><h2>My profile</h2><p className="muted">Manage the personal details associated with your account.</p></div></div><div className="panel form-panel"><div className="profile-banner"><div className="avatar avatar-large">{user.name?.[0]}</div><div><h3>{user.name}</h3><p>{user.role}</p></div></div><form onSubmit={submit} className="form-stack">{error && <Notice>{error}</Notice>}{message && <Notice tone="success">{message}</Notice>}<label>Full name<input required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} /></label><label>Email address<input type="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} /></label><label>Phone number<input value={form.phoneNumber} onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })} /></label><Button disabled={busy}>{busy ? 'Saving…' : 'Save changes'}</Button></form></div></section>
}

export function Admin() { return <section className="page"><div className="page-intro"><div><span className="eyebrow">Administration</span><h2>Operations overview</h2><p className="muted">Review platform records using the existing service APIs.</p></div></div><div className="notice notice-info"><ShieldCheck size={18} /><span>Administrative list views are enabled for your ADMIN role. Certificate creation, deletion, and revocation are not exposed here because the current backend does not provide dedicated role-protected operations for them.</span></div><div className="stat-grid"><Link to="/applications" className="stat-card stat-link"><span className="stat-icon blue"><ClipboardList size={19} /></span><small>Review</small><strong>Applications</strong><span className="stat-caption">View all submissions →</span></Link><Link to="/certificates" className="stat-card stat-link"><span className="stat-icon green"><Award size={19} /></span><small>Review</small><strong>Certificates</strong><span className="stat-caption">View all issued credentials →</span></Link></div></section> }

export function Detail({ type }) {
  const { user } = useAuth(); const [item, setItem] = useState(null); const [recipient, setRecipient] = useState(null); const [error, setError] = useState(''); const { id } = useParams()
  useEffect(() => { (async () => { try { const { data } = type === 'application' ? await applicationApi.get(id) : await certificateApi.get(id); if (type === 'certificate') { const response = await authApi.profile(data.userId); setRecipient(response.data) } setItem(data) } catch (e) { setError(apiError(e)) } })() }, [id, type])
  if (error) return <section className="page"><Notice>{error}</Notice></section>
  if (!item) return <section className="page"><p className="muted">Loading details…</p></section>
  if (type === 'certificate') return <CertificateDocument certificate={item} recipient={recipient} isAdmin={user?.role === 'ADMIN'} />
  return <section className="page narrow-page"><Link to="/applications" className="back-link">← Back</Link><div className="page-intro"><div><span className="eyebrow">Application detail</span><h2>{item.courseName}</h2><p className="muted">{item.applicationId}</p></div><span className={statusClass(item.status)}>{item.status}</span></div><div className="panel detail-grid">{Object.entries(item).map(([key, value]) => <div key={key}><small>{key.replace(/[A-Z]/g, (letter) => ` ${letter}`).replace(/^./, (letter) => letter.toUpperCase())}</small><strong className={key === 'status' ? statusClass(value) : ''}>{key.toLowerCase().includes('date') || key.endsWith('At') ? formatDate(value) : String(value ?? '—')}</strong></div>)}</div>{item.userId === user.userId && <p className="muted detail-note">Application changes are managed by the service workflow.</p>}</section>
}

function CertificateDocument({ certificate: initialCertificate, recipient, isAdmin }) {
  const [certificate, setCertificate] = useState(initialCertificate)
  const [expiryDate, setExpiryDate] = useState(initialCertificate.expiryDate || '')
  const [adminMessage, setAdminMessage] = useState('')
  const [adminError, setAdminError] = useState('')
  const [adminBusy, setAdminBusy] = useState(false)

  async function changeExpiry(event) {
    event.preventDefault()
    setAdminBusy(true)
    setAdminMessage('')
    setAdminError('')
    try {
      const { data } = await certificateApi.updateExpiry(certificate.certificateId, expiryDate)
      setCertificate(data)
      setExpiryDate(data.expiryDate)
      setAdminMessage('Certificate expiry date updated and its digital signature was regenerated.')
    } catch (error) {
      setAdminError(apiError(error))
    } finally {
      setAdminBusy(false)
    }
  }

  async function revoke() {
    if (!window.confirm('Revoke this certificate? This action cannot be undone.')) return
    setAdminBusy(true)
    setAdminMessage('')
    setAdminError('')
    try {
      const { data } = await certificateApi.revoke(certificate.certificateId)
      setCertificate(data)
      setAdminMessage('Certificate revoked successfully.')
    } catch (error) {
      setAdminError(apiError(error))
    } finally {
      setAdminBusy(false)
    }
  }

  function downloadCertificate() {
    const escapeHtml = (value) => String(value ?? '—').replace(/[&<>"']/g, (character) => ({
      '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    }[character]))
    const recipientName = recipient?.name || 'Certificate recipient'
    const html = `<!doctype html><html><head><meta charset="UTF-8"><title>CertiVexa Certificate ${escapeHtml(certificate.certificateId)}</title><style>body{font-family:Georgia,serif;background:#f2f4f8;padding:40px;color:#172033}.certificate{background:#fff;border:12px solid #243b8f;outline:2px solid #c7a64b;outline-offset:-25px;max-width:900px;margin:auto;padding:100px 80px;text-align:center}.brand{font:700 28px Arial;color:#243b8f}.eyebrow{letter-spacing:4px;color:#6b7280;font:700 12px Arial}.title{font-size:48px;color:#243b8f;margin:35px 0 15px}.recipient{font-size:38px;color:#172033;font-weight:bold;margin:20px 0 8px}.course{font-size:28px;font-weight:bold;color:#243b8f}..meta{display:flex;justify-content:center;gap:50px;margin:40px 0;font:14px Arial}.signature{font-family:cursive;font-size:30px;color:#243b8f}.line{border-top:1px solid #aaa;width:220px;margin:0 auto 8px}.small{font:11px Arial;color:#6b7280}@media print{body{background:#fff;padding:0}.certificate{box-shadow:none}}</style></head><body><main class="certificate"><div class="brand">◈ CertiVexa</div><div class="eyebrow">CERTIFICATE OF ACHIEVEMENT</div><div class="title">Certificate of Completion</div><p>This certificate is proudly presented to</p><div class="recipient">${escapeHtml(recipientName)}</div><p>for successfully completing</p><div class="course">${escapeHtml(certificate.courseName)}</div><p>and demonstrating the commitment required to earn this credential.</p><div class="meta"><span><b>Issued</b><br>${escapeHtml(formatDate(certificate.issueDate))}</span><span><b>Valid until</b><br>${escapeHtml(formatDate(certificate.expiryDate))}</span></div><div class="signature">CertiVexa</div><div class="line"></div><div class="small">Authorized digital signature · CertiVexa Certification Authority</div><p class="small">Certificate ID: ${escapeHtml(certificate.certificateId)}</p></main></body></html>`
    const link = document.createElement('a')
    link.href = URL.createObjectURL(new Blob([html], { type: 'text/html' }))
    link.download = `certivexa-certificate-${certificate.certificateId}.html`
    link.click()
    URL.revokeObjectURL(link.href)
  }

  return <section className="page certificate-page">
    <div className="certificate-toolbar"><Link to="/certificates" className="back-link">← Back to certificates</Link><div><button className="button button-secondary" onClick={() => window.print()}><Printer size={17} /> Print / Save PDF</button><button className="button button-primary" onClick={downloadCertificate}><Download size={17} /> Download certificate</button></div></div>
    <article className="certificate-document">
      <div className="certificate-inner">
        <div className="certificate-brand"><span className="certificate-logo"><ShieldCheck size={26} /></span><strong>Certi<span>Vexa</span></strong></div>
        <span className="certificate-kicker">CERTIFICATE OF ACHIEVEMENT</span>
        <h2>Certificate of Completion</h2>
        <p className="certificate-presented">This certificate is proudly presented to</p>
        <h3 className="certificate-recipient">{recipient?.name || 'Certificate recipient'}</h3>
        <p className="certificate-presented">for successfully completing</p>
        <h3>{certificate.courseName}</h3>
        <p className="certificate-copy">This credential has been digitally issued and secured by the CertiVexa Certification Authority.</p>
        <div className="certificate-meta"><div><small>ISSUE DATE</small><strong>{formatDate(certificate.issueDate)}</strong></div><div><small>VALID UNTIL</small><strong>{formatDate(certificate.expiryDate)}</strong></div><div><small>STATUS</small><strong>{certificate.status}</strong></div></div>
        <div className="certificate-signature"><span className="signature-script">CertiVexa</span><span className="signature-line"></span><small>Authorized digital signature</small></div>
        <div className="certificate-footer"><span>Certificate ID: {certificate.certificateId}</span><span>SHA-256 secured</span></div>
      </div>
    </article>
    {isAdmin && <div className="panel certificate-admin-panel">
      <div><span className="eyebrow">Administrator controls</span><h3>Manage certificate lifecycle</h3><p className="muted">Changing the expiry date regenerates the certificate hash and digital signature. Revocation is permanent.</p></div>
      {adminError && <Notice>{adminError}</Notice>}
      {adminMessage && <Notice tone="success">{adminMessage}</Notice>}
      <div className="certificate-admin-actions">
        <form onSubmit={changeExpiry}><label>Expiry date<input type="date" min={certificate.issueDate} value={expiryDate} onChange={(event) => setExpiryDate(event.target.value)} required /></label><Button disabled={adminBusy || certificate.status === 'REVOKED'}>{adminBusy ? 'Saving…' : 'Update expiry date'}</Button></form>
        <button className="button button-danger" disabled={adminBusy || certificate.status === 'REVOKED'} onClick={revoke}>{certificate.status === 'REVOKED' ? 'Certificate revoked' : 'Revoke certificate'}</button>
      </div>
    </div>}
    <div className="certificate-actions"><Link to="/verify" className="button button-secondary"><ShieldCheck size={17} /> Verify this certificate</Link><p className="muted">Use “Print / Save PDF” to create a polished PDF copy, or download a standalone HTML certificate.</p></div>
  </section>
}

export function SimplePage({ title, text, link, label }) { return <div className="simple-page"><ShieldCheck size={40} /><h2>{title}</h2><p>{text}</p><Link to={link} className="button button-primary">{label}</Link></div> }

export default function App() {
  return <Routes><Route path="/" element={<Landing />} /><Route path="/login" element={<Login />} /><Route path="/register" element={<Register />} /><Route path="/verify" element={<Verify />} /><Route path="/unauthorized" element={<SimplePage title="Access denied" text="Your account does not have permission to view this area." link="/" label="Return home" />} /><Route path="/dashboard" element={<Protected><Dashboard /></Protected>} /><Route path="/applications" element={<Protected><Applications /></Protected>} /><Route path="/applications/new" element={<Protected><SubmitApplication /></Protected>} /><Route path="/applications/:id" element={<Protected><Detail type="application" /></Protected>} /><Route path="/certificates" element={<Protected><Certificates /></Protected>} /><Route path="/certificates/:id" element={<Protected><Detail type="certificate" /></Protected>} /><Route path="/verify" element={<Verify />} /><Route path="/profile" element={<Protected><Profile /></Protected>} /><Route path="/admin" element={<Protected admin><Admin /></Protected>} /><Route path="*" element={<SimplePage title="Page not found" text="The page you requested does not exist." link="/" label="Return home" />} /></Routes>
}
