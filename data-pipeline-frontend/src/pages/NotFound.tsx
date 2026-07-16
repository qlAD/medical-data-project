import {Link} from 'react-router-dom'

export default function NotFound() {
    return (
        <div className="max-w-4xl mx-auto px-6 py-12 text-center">
            <h1 className="text-4xl font-bold text-academic-primary mb-4">404</h1>
            <p className="text-sm text-academic-gray mb-6">页面不存在</p>
            <Link
                to="/"
                className="text-sm bg-academic-primary text-white px-4 py-2 hover:bg-academic-secondary transition-colors inline-block"
            >
                返回首页
            </Link>
        </div>
    )
}
