import Swal from 'sweetalert2';

export function toast(
  title: string,
  icon: 'success' | 'error' | 'info' | 'warning' = 'success'
) {
  const config = {
    success: {
      background: '#067c32',
      color: '#fff',
    },
    error: {
      background: '#dc2626',
      color: '#fff',
    },
    warning: {
      background: '#f59e0b',
      color: '#fff',
    },
    info: {
      background: '#2563eb',
      color: '#fff',
    },
  };

  return Swal.fire({
    title,
    icon,
    toast: true,
    position: 'top-end',
    showConfirmButton: false,
    timer: 3500,
    timerProgressBar: true,
    iconColor: '#fff',
    ...config[icon],
  });
}

export function confirmAction(title: string, text = 'Esta accion se aplicara de inmediato.') {
  return Swal.fire({
    title,
    text,
    icon: 'warning',
    showCancelButton: true,
    confirmButtonText: 'Confirmar',
    cancelButtonText: 'Cancelar',
    confirmButtonColor: '#F87914',
    cancelButtonColor: '#4c5975',
    background: '#fff8ed',
    color: 'black'
  });
}

export function reportError(error: unknown) {
  const message = typeof error === 'object' && error && 'error' in error
    ? String((error as { error?: { message?: string } }).error?.message ?? 'No se pudo completar la operacion.')
    : 'No se pudo completar la operacion.';
  return toast(message, 'error');
}
