import {Component, type ReactNode} from 'react'

interface Props {
    children: ReactNode
}

interface State {
    hasError: boolean;
    error: Error | null
}

export default class ErrorBoundary extends Component<Props, State> {
    state: State = {hasError: false, error: null}

    static getDerivedStateFromError(error: Error): State {
        return {hasError: true, error}
    }

    render() {
        if (this.state.hasError) {
            return (
                <div className="min-h-screen flex items-center justify-center bg-academic-bg">
                    <div className="text-center max-w-md px-6">
                        <h1 className="text-2xl font-bold text-academic-primary mb-4">出错了</h1>
                        <p className="text-sm text-academic-gray mb-6">
                            页面遇到意外错误，请刷新重试。
                        </p>
                        <button
                            onClick={() => {
                                this.setState({hasError: false});
                                window.location.reload()
                            }}
                            className="text-sm bg-academic-primary text-white px-4 py-2 hover:bg-academic-secondary transition-colors"
                        >
                            刷新页面
                        </button>
                    </div>
                </div>
            )
        }
        return this.props.children
    }
}
