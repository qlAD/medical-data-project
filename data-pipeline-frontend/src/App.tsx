import {BrowserRouter, Routes, Route} from 'react-router-dom'
import ErrorBoundary from './components/ErrorBoundary'
import Layout from './components/Layout'
import Dashboard from './pages/Dashboard'
import EntityPage from './pages/EntityPage'
import ExportPage from './pages/ExportPage'
import NotFound from './pages/NotFound'

export default function App() {
    return (
        <ErrorBoundary>
            <BrowserRouter>
                <Routes>
                    <Route element={<Layout/>}>
                        <Route index element={<Dashboard/>}/>
                        <Route path=":entity" element={<EntityPage/>}/>
                        <Route path="export" element={<ExportPage/>}/>
                        <Route path="*" element={<NotFound/>}/>
                    </Route>
                </Routes>
            </BrowserRouter>
        </ErrorBoundary>
    )
}
