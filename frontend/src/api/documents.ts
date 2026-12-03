import { api } from './axios';
import type { Document } from '../types/api';

export const documentsApi = {
  byPatient: (patientId: number) => api.get<Document[]>(`/documents/patient/${patientId}`).then((r) => r.data),
  upload: (patientId: number, file: File) => {
    const form = new FormData();
    form.append('patientId', String(patientId));
    form.append('file', file);
    return api.post<Document>('/documents', form, { headers: { 'Content-Type': 'multipart/form-data' } }).then((r) => r.data);
  },
  download: (id: number) => api.get(`/documents/${id}/download`, { responseType: 'blob' }).then((r) => r.data as Blob),
  remove: (id: number) => api.delete<void>(`/documents/${id}`).then(() => undefined),
};
