import {afterEach, describe, expect, it, vi} from 'vitest'
import {api} from './api'

function mockFetch(impl: (url: string, init?: RequestInit) => Response) {
    vi.stubGlobal('fetch', vi.fn((url: string, init?: RequestInit) =>
        Promise.resolve(impl(url, init))
    ))
}

function jsonResponse(body: unknown, ok = true, status = 200): Response {
    return {
        ok,
        status,
        statusText: ok ? 'OK' : 'Error',
        json: () => Promise.resolve(body),
    } as unknown as Response
}

afterEach(() => vi.unstubAllGlobals())

describe('api client', () => {
    it('health() unwraps the data envelope', async () => {
        mockFetch(() => jsonResponse({success: true, data: {diseases: 3, drugs: 5, hospitals: 2}}))
        const health = await api.health()
        expect(health).toEqual({diseases: 3, drugs: 5, hospitals: 2})
        expect(fetch).toHaveBeenCalledWith('/api/pipeline/health')
    })

    it('startCrawl() issues a POST', async () => {
        mockFetch(() => jsonResponse({success: true, data: {taskId: 't1', status: 'running'}}))
        const result = await api.startCrawl()
        expect(result).toEqual({taskId: 't1', status: 'running'})
        expect(fetch).toHaveBeenCalledWith('/api/pipeline/crawl', {method: 'POST'})
    })

    it('throws on a non-OK HTTP status', async () => {
        mockFetch(() => jsonResponse({}, false, 500))
        await expect(api.health()).rejects.toThrow(/500/)
    })

    it('throws the API error message when success is false', async () => {
        mockFetch(() => jsonResponse({success: false, error: '未知实体'}))
        await expect(api.stats('disease')).rejects.toThrow('未知实体')
    })

    it('builds chart and export URLs without fetching', () => {
        expect(api.chartUrl('drug', 2)).toBe('/api/pipeline/chart/drug/2')
        expect(api.exportUrl('hospital', 'csv')).toBe('/api/pipeline/export/hospital/csv')
    })
})
