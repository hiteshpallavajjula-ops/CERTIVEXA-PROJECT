import { useEffect, useMemo, useState } from 'react'
import { Activity, Award, CheckCircle2, ClipboardList, Clock3, ShieldCheck, Users, XCircle } from 'lucide-react'
import { applicationApi, authApi, certificateApi } from '../api/services'
import { apiError } from '../api/client'
import { Button, Empty, Notice } from '../components/ui'

const formatDate = (value) => value ? new Date(value).toLocaleDateString() : '—'
const statusClass = (value) => `status status-${String(value || 'unknown').toLowerCase()}`

function Stat({ icon: Icon, tone, label, value, detail }) {
  return <div className="admin-stat">
    <span className={`admin-stat-icon ${tone}`}><Icon size={19} /></span>
    <div><small>{label}</small><strong>{value}</strong><span>{detail}</span></div>
  </div>
}

export default function AdminPage() {
  const [data, setData] = useState({ users: null, applications: null, certificates: null })
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [busyId, setBusyId] = useState('')
  const [filter, setFilter] = useState('PENDING')

  async function load() {
    setError('')
    try {
      const [users, applications, certificates] = await Promise.all([
        authApi.listAll(),
        applicationApi.listAll(),
        certificateApi.listAll()
      ])
      setData({
        users: users.data,
        applications: applications.data,
        certificates: certificates.data
      })
    } catch (err) {
      setError(apiError(err))
    }
  }

  useEffect(() => { load() }, [])

  const applications = data.applications || []
  const visibleApplications = useMemo(
    () => filter === 'ALL' ? applications : applications.filter((item) => item.status === filter),
    [applications, filter]
  )
  const pendingCount = applications.filter((item) => item.status === 'PENDING').length
  const approvedCount = applications.filter((item) => item.status === 'APPROVED').length
  const rejectedCount = applications.filter((item) => item.status === 'REJECTED').length
  const activeCertificates = (data.certificates || []).filter((item) => item.status === 'ACTIVE').length

  async function updateStatus(applicationId, status) {
    setBusyId(applicationId)
    setError('')
    setNotice('')
    try {
      await applicationApi.updateStatus(applicationId, { status })
      setData((current) => ({
        ...current,
        applications: current.applications.map((application) =>
          application.applicationId === applicationId
            ? { ...application, status }
            : application
        )
      }))
      setNotice(`Application ${applicationId} was marked ${status.toLowerCase()}.`)
    } catch (err) {
      setError(apiError(err))
    } finally {
      setBusyId('')
    }
  }

  return <section className="page admin-page">
    <div className="admin-hero">
      <div>
        <span className="eyebrow">Administration console</span>
        <h2>Review the certification workspace.</h2>
        <p>Monitor users, review applications, and approve or reject requests. Application creation is intentionally unavailable for administrator accounts.</p>
      </div>
      <div className="admin-hero-badge"><ShieldCheck size={24} /><span><strong>Admin mode</strong><small>Controlled operations only</small></span></div>
    </div>

    {error && <Notice>{error}</Notice>}
    {notice && <Notice tone="success">{notice}</Notice>}

    <div className="admin-stat-grid">
      <Stat icon={ClipboardList} tone="blue" label="Total applications" value={data.applications ? applications.length : '—'} detail="All submissions" />
      <Stat icon={Clock3} tone="amber" label="Needs review" value={data.applications ? pendingCount : '—'} detail="Pending decisions" />
      <Stat icon={Users} tone="purple" label="Registered users" value={data.users ? data.users.length : '—'} detail="Platform accounts" />
      <Stat icon={Award} tone="green" label="Active certificates" value={data.certificates ? activeCertificates : '—'} detail={`${data.certificates ? data.certificates.length : '—'} issued total`} />
    </div>

    <div className="admin-overview-grid">
      <div className="panel admin-status-panel">
        <div className="panel-heading"><div><span className="eyebrow">Application pipeline</span><h3>Decision summary</h3></div><Activity size={20} /></div>
        <div className="admin-pipeline">
          <button onClick={() => setFilter('PENDING')} className={filter === 'PENDING' ? 'selected' : ''}><Clock3 size={18} /><strong>{data.applications ? pendingCount : '—'}</strong><span>Pending</span></button>
          <button onClick={() => setFilter('APPROVED')} className={filter === 'APPROVED' ? 'selected' : ''}><CheckCircle2 size={18} /><strong>{data.applications ? approvedCount : '—'}</strong><span>Approved</span></button>
          <button onClick={() => setFilter('REJECTED')} className={filter === 'REJECTED' ? 'selected' : ''}><XCircle size={18} /><strong>{data.applications ? rejectedCount : '—'}</strong><span>Rejected</span></button>
        </div>
      </div>
      <div className="panel admin-permissions">
        <span className="eyebrow">Admin permissions</span>
        <h3>Focused access</h3>
        <p className="muted">You can review platform records and change application decisions. Creating applications and editing personal user records are not available in this console.</p>
      </div>
    </div>

    <div className="panel admin-applications-panel">
      <div className="panel-heading">
        <div><span className="eyebrow">Work queue</span><h3>Application review</h3></div>
        <div className="filter-tabs">{['PENDING', 'APPROVED', 'REJECTED', 'ALL'].map((value) => <button key={value} className={filter === value ? 'selected' : ''} onClick={() => setFilter(value)}>{value === 'ALL' ? 'All' : value}</button>)}</div>
      </div>
      {data.applications === null ? <p className="muted">Loading applications…</p> : visibleApplications.length === 0 ? <Empty text={`No ${filter.toLowerCase()} applications.`} /> : <div className="table-wrap"><table><thead><tr><th>Application</th><th>User</th><th>Course</th><th>Submitted</th><th>Status</th><th>Decision</th></tr></thead><tbody>{visibleApplications.map((application) => <tr key={application.applicationId}><td><strong className="table-id">{application.applicationId}</strong></td><td>{application.userId}</td><td>{application.courseName}</td><td>{formatDate(application.applicationDate)}</td><td><span className={statusClass(application.status)}>{application.status}</span></td><td>{application.status === 'PENDING' ? <div className="admin-actions"><Button variant="secondary" disabled={busyId === application.applicationId} onClick={() => updateStatus(application.applicationId, 'APPROVED')}>Approve</Button><button className="text-button danger" disabled={busyId === application.applicationId} onClick={() => updateStatus(application.applicationId, 'REJECTED')}>Reject</button></div> : <span className="muted">Finalized</span>}</td></tr>)}</tbody></table></div>}
    </div>
  </section>
}
