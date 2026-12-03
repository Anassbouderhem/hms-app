import { type FormEvent, useEffect, useState } from 'react';
import { documentsApi } from '../api/documents';
import { useAuth } from '../auth/AuthContext';
import type { Document } from '../types/api';

export default function DocumentsPage() {
  const { user } = useAuth();
  const [patientId, setPatientId] = useState('');
  const [file, setFile] = useState<File | null>(null);
  const [list, setList] = useState<Document[]>([]);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    if (!patientId) return;
    try { setList(await documentsApi.byPatient(Number(patientId))); setError(null); }
    catch (e) { setError(extractError(e)); }
  };
  useEffect(() => { setList([]); }, [user?.role]);

  const onUpload = async (e: FormEvent) => {
    e.preventDefault();
    if (!file || !patientId) return;
    try { await documentsApi.upload(Number(patientId), file); setFile(null); await load(); }
    catch (e) { setError(extractError(e)); }
  };
  const onDownload = async (document: Document) => {
    const blob = await documentsApi.download(document.id);
    const url = URL.createObjectURL(blob);
    const anchor = window.document.createElement('a');
    anchor.href = url; anchor.download = document.originalFilename; anchor.click(); URL.revokeObjectURL(url);
  };
  const onDelete = async (id: number) => { try { await documentsApi.remove(id); await load(); } catch (e) { setError(extractError(e)); } };
  const canDelete = user?.role === 'ADMIN';

  return <div>
    <div className="mb-6"><h1 className="page-title">Documents</h1><p className="page-sub">Upload and retrieve patient documents in Object Storage.</p></div>
    <form onSubmit={onUpload} className="card card-pad mb-6 grid gap-4 sm:grid-cols-3">
      <label><span className="label">Patient ID</span><input className="input" type="number" required value={patientId} onChange={(e) => setPatientId(e.target.value)} /></label>
      <label><span className="label">Document (max 25 MB)</span><input className="input" type="file" required onChange={(e) => setFile(e.target.files?.[0] ?? null)} /></label>
      <div className="flex items-end gap-2"><button className="btn-primary" type="submit">Upload</button><button className="btn-secondary" type="button" onClick={load}>Load</button></div>
    </form>
    {error && <div className="alert-error mb-4">{error}</div>}
    <div className="card overflow-hidden"><table className="table-modern"><thead><tr><th>File</th><th>Patient</th><th>Size</th><th>Date</th><th className="text-right">Actions</th></tr></thead><tbody>
      {list.map((d) => <tr key={d.id}><td>{d.originalFilename}</td><td>#{d.patientId}</td><td>{formatSize(d.size)}</td><td>{new Date(d.uploadedAt).toLocaleString()}</td><td className="text-right"><button className="mr-3 text-sm font-medium text-brand-700 hover:underline" onClick={() => onDownload(d)}>Download</button>{canDelete && <button className="text-sm font-medium text-red-600 hover:underline" onClick={() => onDelete(d.id)}>Delete</button>}</td></tr>)}
      {list.length === 0 && <tr><td colSpan={5} className="px-4 py-10 text-center text-sm text-slate-500">Enter a patient ID and load documents.</td></tr>}
    </tbody></table></div>
  </div>;
}

function formatSize(size: number) { return size < 1024 * 1024 ? `${Math.ceil(size / 1024)} KB` : `${(size / 1024 / 1024).toFixed(1)} MB`; }
function extractError(err: unknown): string { if (typeof err === 'object' && err !== null && 'response' in err) { const r = (err as { response?: { data?: { message?: string } } }).response; if (r?.data?.message) return r.data.message; } return err instanceof Error ? err.message : 'Request failed'; }
