import { ReloadOutlined } from '@ant-design/icons'
import {
  Alert,
  Button,
  Card,
  Col,
  Flex,
  Input,
  InputNumber,
  Row,
  Space,
  Spin,
  Tabs,
  Tag,
  Typography,
} from 'antd'
import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  fetchCephJson,
  fetchOverview,
  toQueryString,
  type OverviewPayload,
} from './api/ceph'
import './App.css'

const { Title, Text, Paragraph } = Typography

type TabId = 'overview' | 'hosts' | 'osd' | 'rbd'

function summarizeSection(data: unknown): string {
  if (data === null || data === undefined) return '—'
  if (typeof data === 'object' && !Array.isArray(data)) {
    const o = data as Record<string, unknown>
    const keys = ['health', 'status', 'fsid', 'version', 'name']
    for (const k of keys) {
      if (o[k] !== undefined && o[k] !== null) {
        return String(o[k])
      }
    }
  }
  if (Array.isArray(data)) {
    return `${data.length}건`
  }
  return JSON.stringify(data).slice(0, 120)
}

function SectionCard({ title, payload }: { title: string; payload: unknown }) {
  const subtitle = summarizeSection(payload)
  return (
    <Card
      bordered
      size="small"
      styles={{ body: { paddingTop: 12 } }}
      title={
        <Flex justify="space-between" align="center" gap={8} wrap="wrap">
          <Title level={5} style={{ margin: 0 }}>
            {title}
          </Title>
          <Tag color="processing">{subtitle}</Tag>
        </Flex>
      }
    >
      <pre className="rca-json-pre">{JSON.stringify(payload, null, 2)}</pre>
    </Card>
  )
}

function PaginatedListPanel({
  title,
  apiPath,
  docHint,
}: {
  title: string
  apiPath: string
  docHint: string
}) {
  const [offset, setOffset] = useState(0)
  const [limit, setLimit] = useState(10)
  const [search, setSearch] = useState('')
  const [sortParams, setSortParams] = useState('')
  const [data, setData] = useState<unknown>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const load = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const params: Record<string, string | number | string[] | undefined> = {
        offset,
        limit,
      }
      if (search.trim()) params.search = search.trim()

      if (sortParams.trim()) {
        const sorts = sortParams
          .split('\n')
          .map((l) => l.trim())
          .filter(Boolean)
        if (sorts.length > 0) {
          params.sort = sorts
        }
      }

      const json = await fetchCephJson(apiPath, params)
      setData(json)
    } catch (e) {
      setError(e instanceof Error ? e.message : String(e))
      setData(null)
    } finally {
      setLoading(false)
    }
  }, [apiPath, limit, offset, search, sortParams])

  const previewUrl = `${apiPath}${toQueryString({
    offset,
    limit,
    ...(search.trim() ? { search: search.trim() } : {}),
  })}`

  return (
    <div className="rca-content-block">
      <div style={{ marginBottom: 16 }}>
        <Title level={4} style={{ margin: '0 0 4px' }}>
          {title}
        </Title>
        <Paragraph type="secondary" style={{ margin: 0 }}>
          {docHint}
        </Paragraph>
      </div>

      <Card bordered size="small">
        <Space direction="vertical" size="middle" style={{ width: '100%' }}>
          <Row gutter={[16, 16]}>
            <Col xs={24} sm={12} md={8}>
              <Text type="secondary">offset</Text>
              <InputNumber min={0} style={{ width: '100%', marginTop: 4 }} value={offset} onChange={(v) => setOffset(Number(v ?? 0))} />
            </Col>
            <Col xs={24} sm={12} md={8}>
              <Text type="secondary">limit</Text>
              <InputNumber min={1} max={500} style={{ width: '100%', marginTop: 4 }} value={limit} onChange={(v) => setLimit(Number(v ?? 10))} />
            </Col>
            <Col xs={24} md={8}>
              <Text type="secondary">search</Text>
              <Input
                style={{ marginTop: 4 }}
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="호스트명 등"
              />
            </Col>
            <Col span={24}>
              <Text type="secondary">sort (줄마다 하나 — 호스트·RBD: asc/desc 다음 줄 컬럼)</Text>
              <Input.TextArea rows={2} style={{ marginTop: 4 }} value={sortParams} onChange={(e) => setSortParams(e.target.value)} placeholder={'asc\nhostname'} />
            </Col>
          </Row>

          <Flex gap="small" wrap="wrap" align="center">
            <Button type="primary" onClick={() => void load()} loading={loading}>
              조회
            </Button>
            <Text type="secondary" style={{ fontSize: 12, wordBreak: 'break-all', flex: 1 }}>
              {previewUrl}
            </Text>
          </Flex>

          {error && <Alert type="error" message={error} showIcon />}

          {data !== null && !error && (
            <pre className="rca-json-pre rca-json-pre-lg">{JSON.stringify(data, null, 2)}</pre>
          )}
        </Space>
      </Card>
    </div>
  )
}

export default function App() {
  const [tab, setTab] = useState<TabId>('overview')
  const [data, setData] = useState<OverviewPayload | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const load = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const overview = await fetchOverview()
      setData(overview)
    } catch (e) {
      setError(e instanceof Error ? e.message : String(e))
      setData(null)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    void load()
  }, [load])

  const overviewTab = useMemo(
    () => (
      <>
        {error && (
          <Alert
            type="error"
            showIcon
            message="연결 오류"
            description={
              <>
                <Paragraph style={{ marginBottom: 8 }}>{error}</Paragraph>
                <Text type="secondary">
                  백엔드(<code>http://127.0.0.1:8080</code>)와 Ceph Dashboard URL·계정 환경 변수를 확인하세요.
                </Text>
              </>
            }
          />
        )}

        {!error && data && (
          <Spin spinning={loading}>
            <Row gutter={[16, 16]}>
              <Col xs={24} lg={12} xl={8}>
                <SectionCard title="Cluster" payload={data.cluster} />
              </Col>
              <Col xs={24} lg={12} xl={8}>
                <SectionCard title="Health (minimal)" payload={data.healthMinimal} />
              </Col>
              <Col xs={24} lg={12} xl={8}>
                <SectionCard title="Pools" payload={data.pools} />
              </Col>
              <Col xs={24} lg={12} xl={8}>
                <SectionCard title="OSDs" payload={data.osds} />
              </Col>
              <Col xs={24} lg={12} xl={8}>
                <SectionCard title="Monitors" payload={data.monitors} />
              </Col>
            </Row>
          </Spin>
        )}

        {!loading && !error && !data && (
          <Alert type="info" message="표시할 데이터가 없습니다. 백엔드 설정을 확인하세요." />
        )}
      </>
    ),
    [data, error, loading],
  )

  const tabItems = useMemo(
    () => [
      { key: 'overview', label: '요약', children: overviewTab },
      {
        key: 'hosts',
        label: '호스트 목록',
        children: (
          <PaginatedListPanel
            title="호스트 목록"
            apiPath="/api/v1/ceph/cluster/hosts"
            docHint="업스트림: GET /api/host — offset, limit, search, sort(다중)"
          />
        ),
      },
      {
        key: 'osd',
        label: 'OSD 목록',
        children: (
          <PaginatedListPanel
            title="OSD 목록"
            apiPath="/api/v1/ceph/cluster/osd"
            docHint="업스트림: GET /api/osd — offset, limit, sort 등 쿼리 전달"
          />
        ),
      },
      {
        key: 'rbd',
        label: 'RBD 이미지',
        children: (
          <PaginatedListPanel
            title="블록 이미지 (RBD)"
            apiPath="/api/v1/ceph/rbd/images"
            docHint="업스트림: GET /api/rbd/image/tab/image — 풀 기준 정렬 등"
          />
        ),
      },
    ],
    [overviewTab],
  )

  return (
    <div className="rca-shell">
      <header className="rca-header-bar">
        <div className="rca-header-inner">
          <div className="rca-brand">
            <p className="rca-eyebrow">분산스토리지 · Ceph Dashboard 프록시</p>
            <Title level={4} style={{ margin: 0 }}>
              Ceph Vibe
            </Title>
          </div>
          <Space>
            {tab === 'overview' && (
              <Button type="primary" ghost icon={<ReloadOutlined />} onClick={() => void load()} loading={loading}>
                다시 조회
              </Button>
            )}
          </Space>
        </div>
      </header>

      <div className="rca-page-container">
        <div className="rca-main-panel">
          <div className="rca-panel-header">
            <Title level={5} style={{ margin: '0 0 8px' }}>
              클러스터 뷰
            </Title>
            <Text type="secondary">
              호스트·OSD는 Dashboard 경로 <code>/api/host</code>, <code>/api/osd</code> 로 프록시합니다. RBD는{' '}
              <code>/api/rbd/image/tab/image</code> 입니다.
            </Text>
          </div>

          <div className="rca-panel-body">
            <Tabs activeKey={tab} onChange={(k) => setTab(k as TabId)} items={tabItems} />
          </div>
        </div>
      </div>
    </div>
  )
}
