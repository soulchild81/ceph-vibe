export type OverviewPayload = Record<string, unknown>

export async function fetchOverview(): Promise<OverviewPayload> {
  const res = await fetch('/api/v1/ceph/overview')
  if (!res.ok) {
    const text = await res.text()
    throw new Error(text || `HTTP ${res.status}`)
  }
  return res.json() as Promise<OverviewPayload>
}

/** 쿼리스트링 생성 — 동일 키 반복(sort 등)은 배열로 전달 */
export function toQueryString(params: Record<string, string | number | string[] | undefined>): string {
  const u = new URLSearchParams()
  for (const [key, value] of Object.entries(params)) {
    if (value === undefined || value === '') continue
    if (Array.isArray(value)) {
      for (const item of value) {
        if (item !== undefined && item !== '') u.append(key, String(item))
      }
    } else {
      u.append(key, String(value))
    }
  }
  const s = u.toString()
  return s ? `?${s}` : ''
}

export async function fetchCephJson(path: string, params?: Record<string, string | number | string[] | undefined>) {
  const qs = params ? toQueryString(params) : ''
  const res = await fetch(`${path}${qs}`)
  if (!res.ok) {
    const text = await res.text()
    throw new Error(text || `HTTP ${res.status}`)
  }
  return res.json() as Promise<unknown>
}
