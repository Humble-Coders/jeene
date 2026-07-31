/// <reference types="vite/client" />

interface ImportMetaEnv {
  /** Overrides the default `/api` dev-proxy prefix, e.g. for a deployed build. */
  readonly VITE_API_BASE?: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
