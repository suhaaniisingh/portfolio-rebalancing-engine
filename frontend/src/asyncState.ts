import type { ApiError } from './api'

/**
 * The lifecycle of one API call. As a discriminated union, TypeScript only lets a component
 * read `data` once it has checked status === 'success', so a half-loaded state can't be rendered.
 */
export type AsyncState<T> =
  | { status: 'idle' }
  | { status: 'loading' }
  | { status: 'success'; data: T }
  | { status: 'error'; error: ApiError }
