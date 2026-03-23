import { useEffect, useState } from 'react'
import './App.css'

const apiBase = '/api/v1/inspections'

function formatPoint(point) {
  if (!point) return '-'
  return `(${point.x.toFixed(3)}, ${point.y.toFixed(3)})`
}

function formatBox(box) {
  if (!box) return '-'
  return `(${box.minX.toFixed(1)}, ${box.minY.toFixed(1)}, ${box.maxX.toFixed(1)}, ${box.maxY.toFixed(1)})`
}

function App() {
  const [boardCode, setBoardCode] = useState('PCB-DEMO-001')
  const [selectedFile, setSelectedFile] = useState(null)
  const [previewUrl, setPreviewUrl] = useState('')
  const [analysis, setAnalysis] = useState(null)
  const [history, setHistory] = useState([])
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    let ignore = false

    async function loadPreview() {
      try {
        setLoading(true)
        setError('')
        const response = await fetch(`${apiBase}/templates/default`)
        if (!response.ok) {
          throw new Error(`Failed to load preview: ${response.status}`)
        }
        const data = await response.json()
        if (ignore) return
        setAnalysis(data)
        setHistory([{ id: crypto.randomUUID(), label: 'Default Preview', data }])
      } catch (loadError) {
        if (!ignore) {
          setError(loadError.message)
        }
      } finally {
        if (!ignore) {
          setLoading(false)
        }
      }
    }

    loadPreview()

    return () => {
      ignore = true
      if (previewUrl) {
        URL.revokeObjectURL(previewUrl)
      }
    }
  }, [])

  function handleFileChange(event) {
    const file = event.target.files?.[0] ?? null
    setSelectedFile(file)

    if (previewUrl) {
      URL.revokeObjectURL(previewUrl)
    }

    if (file) {
      setPreviewUrl(URL.createObjectURL(file))
    } else {
      setPreviewUrl('')
    }
  }

  async function handleAnalyze(event) {
    event.preventDefault()
    if (!selectedFile) {
      setError('분석할 이미지를 먼저 선택하세요.')
      return
    }

    try {
      setSubmitting(true)
      setError('')
      const formData = new FormData()
      formData.append('image', selectedFile)
      formData.append('boardCode', boardCode)

      const response = await fetch(`${apiBase}/analyze`, {
        method: 'POST',
        body: formData,
      })

      if (!response.ok) {
        throw new Error(`Analysis failed: ${response.status}`)
      }

      const data = await response.json()
      setAnalysis(data)
      setHistory((current) => [
        {
          id: crypto.randomUUID(),
          label: selectedFile.name,
          data,
        },
        ...current,
      ].slice(0, 5))
    } catch (submitError) {
      setError(submitError.message)
    } finally {
      setSubmitting(false)
    }
  }

  const detections = analysis?.detectedMarkers ?? []
  const transform = analysis?.transform
  const transformedPoints = analysis?.transformedInspectionPoints ?? []
  const isMockMode = analysis?.visionClientMode === 'mock'

  return (
    <main className="app-shell">
      <section className="hero-panel">
        <div className="hero-copy">
          <p className="eyebrow">Live YOLO Inspection MVP</p>
          <h1>PCB 이미지 업로드 후 YOLO 검출과 OpenCV 중심점 보정을 바로 확인하는 대시보드</h1>
          <p className="hero-text">
            Spring은 세션과 좌표 변환을 관리하고, Python 비전 서비스는 YOLO로
            박스를 찾은 뒤 OpenCV로 중심점을 다시 계산합니다.
          </p>
          {isMockMode ? (
            <div className="mock-banner">
              <strong>Mock Mode</strong>
              <span>
                현재는 Spring mock 검출값을 사용 중이라 어떤 이미지를 넣어도 같은
                좌표가 나옵니다. `vision.client.mode=http`로 바꾸고 Python 비전
                서비스를 실행해야 실제 이미지별 결과가 나옵니다.
              </span>
            </div>
          ) : null}
          <div className="hero-tags">
            <span>Upload</span>
            <span>YOLO Box</span>
            <span>Refined Center</span>
            <span>Rigid Transform</span>
            <span>History</span>
          </div>
        </div>

        <form className="control-panel" onSubmit={handleAnalyze}>
          <div className="panel-header">
            <p className="eyebrow">Inspection Request</p>
            <h2>분석 실행</h2>
          </div>
          <label className="field">
            <span>Board Code</span>
            <input
              value={boardCode}
              onChange={(event) => setBoardCode(event.target.value)}
              placeholder="PCB-DEMO-001"
            />
          </label>
          <label className="upload-box">
            <span>PCB Image</span>
            <input type="file" accept="image/*" onChange={handleFileChange} />
            <strong>{selectedFile ? selectedFile.name : '이미지를 선택하세요'}</strong>
            <small>Spring to Python to YOLO/OpenCV 분석 흐름</small>
          </label>
          <button className="action-button" type="submit" disabled={submitting}>
            {submitting ? '분석 중...' : 'YOLO 분석 실행'}
          </button>
          {error ? <p className="status error">{error}</p> : null}
          {loading ? <p className="status">기본 템플릿 결과를 불러오는 중입니다.</p> : null}
        </form>
      </section>

      <section className="workspace-grid">
        <article className="viewer-card">
          <div className="section-heading">
            <p className="eyebrow">Image Viewer</p>
            <h2>원본 이미지와 검출 레이어</h2>
          </div>
          <div className="image-stage">
            {previewUrl ? (
              <img className="preview-image" src={previewUrl} alt="Uploaded PCB preview" />
            ) : (
              <div className="board-frame">
                {detections.map((detection, index) => (
                  <div
                    className={`overlay-box overlay-${index + 1}`}
                    key={detection.name}
                  >
                    <span className="box-label">{detection.name}</span>
                    <span className="center-dot" />
                  </div>
                ))}
                <span className="inspect p1">P1</span>
                <span className="inspect p2">P2</span>
                <span className="inspect p3">P3</span>
              </div>
            )}
          </div>
          <div className="legend">
            <span><i className="legend-box" /> YOLO Bounding Box</span>
            <span><i className="legend-dot" /> OpenCV Refined Center</span>
          </div>
        </article>

        <article className="result-card">
          <div className="section-heading">
            <p className="eyebrow">Analysis Result</p>
            <h2>변환 결과</h2>
          </div>
          <div className="metric-grid">
            <div>
              <span>Pipeline</span>
              <strong>{analysis?.analysisMode ?? '-'}</strong>
            </div>
            <div>
              <span>Vision Client</span>
              <strong>{analysis?.visionClientMode ?? '-'}</strong>
            </div>
            <div>
              <span>Board</span>
              <strong>{analysis?.boardCode ?? '-'}</strong>
            </div>
            <div>
              <span>dx</span>
              <strong>{transform ? `${transform.translationX} mm` : '-'}</strong>
            </div>
            <div>
              <span>dy</span>
              <strong>{transform ? `${transform.translationY} mm` : '-'}</strong>
            </div>
            <div>
              <span>theta</span>
              <strong>{transform ? `${transform.rotationDegrees} deg` : '-'}</strong>
            </div>
            <div>
              <span>Markers</span>
              <strong>{detections.length}</strong>
            </div>
          </div>
        </article>
      </section>

      <section className="data-grid">
        <article className="table-card">
          <div className="section-heading">
            <p className="eyebrow">Detected Fiducials</p>
            <h2>YOLO + OpenCV 결과</h2>
          </div>
          <div className="result-row header">
            <span>Name</span>
            <span>YOLO Box</span>
            <span>Center</span>
            <span>Score</span>
          </div>
          {detections.map((detection) => (
            <div className="result-row four" key={detection.name}>
              <span>{detection.name}</span>
              <span>{formatBox(detection.yoloBox)}</span>
              <span>{formatPoint(detection.refinedCenter)}</span>
              <span>{`${detection.confidence} / ${detection.qualityScore}`}</span>
            </div>
          ))}
        </article>

        <article className="table-card">
          <div className="section-heading">
            <p className="eyebrow">Inspection Points</p>
            <h2>보정된 검사 좌표</h2>
          </div>
          <div className="result-row header">
            <span>Name</span>
            <span>Design</span>
            <span>Transformed</span>
          </div>
          {transformedPoints.map((point) => (
            <div className="result-row" key={point.name}>
              <span>{point.name}</span>
              <span>{formatPoint(point.designPoint)}</span>
              <span>{formatPoint(point.transformedPoint)}</span>
            </div>
          ))}
        </article>
      </section>

      <section className="section-block">
        <div className="section-heading">
          <p className="eyebrow">Inspection History</p>
          <h2>최근 분석 이력</h2>
        </div>
        <div className="history-list">
          {history.map((item) => (
            <button
              className="history-item"
              key={item.id}
              type="button"
              onClick={() => setAnalysis(item.data)}
            >
              <strong>{item.label}</strong>
              <span>{item.data.boardCode}</span>
              <span>{item.data.imageName}</span>
            </button>
          ))}
        </div>
      </section>
    </main>
  )
}

export default App
