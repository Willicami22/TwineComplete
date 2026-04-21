import Sidebar from "./Sidebar"
import BottomNav from "./BottomNav"

interface AppShellProps {
  children: React.ReactNode
  header?: string
}

export default function AppShell({ children, header }: AppShellProps) {
  return (
    <div className="flex min-h-screen bg-background">
      <Sidebar />

      {/* Main content */}
      <main className="flex-1 max-w-[600px] border-x border-[#2f3336] pb-16 md:pb-0">
        {header && (
          <div className="sticky top-0 z-40 bg-black/80 backdrop-blur-sm border-b border-[#2f3336] px-4 py-3">
            <h1 className="text-foreground text-xl font-bold">{header}</h1>
          </div>
        )}
        {children}
      </main>

      {/* Right sidebar — reserved */}
      <aside className="hidden lg:block w-80 xl:w-96 flex-shrink-0" aria-label="Right sidebar" />

      <BottomNav />
    </div>
  )
}
