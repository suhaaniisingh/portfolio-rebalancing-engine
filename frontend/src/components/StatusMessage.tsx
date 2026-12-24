interface Props {
  kind: 'loading' | 'info' | 'error'
  children: React.ReactNode
}

/** One consistent look for loading, informational and error messages across the page. */
export function StatusMessage({ kind, children }: Props) {
  return (
    <p className={`status status-${kind}`} role={kind === 'error' ? 'alert' : 'status'}>
      {children}
    </p>
  )
}
