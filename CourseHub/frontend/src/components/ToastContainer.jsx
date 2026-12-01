import React from 'react';
import { X } from 'lucide-react';

export default function ToastContainer({ toasts, onDismiss }) {
  if (!toasts.length) return null;
  return (
    <div className="toast-stack" role="status" aria-live="polite">
      {toasts.map((t) => (
        <div key={t.id} className={`toast ${t.type || 'info'}`}>
          <span>{t.message}</span>
          <button
            onClick={() => onDismiss(t.id)}
            style={{ background: 'transparent', border: 'none', color: '#fff', cursor: 'pointer', display: 'grid', placeItems: 'center' }}
            aria-label="Dismiss notification"
          >
            <X size={16} />
          </button>
        </div>
      ))}
    </div>
  );
}
