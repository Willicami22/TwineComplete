import { getSession } from "@/lib/auth"
import { redirect } from "next/navigation"
import { getStream } from "@/lib/api"
import AppShell from "@/components/layout/AppShell"
import Feed from "@/components/post/Feed"

export default async function HomePage() {
  const session = await getSession()
  if (!session) {
    redirect("/auth/login")
  }

  let initialEntries: Awaited<ReturnType<typeof getStream>>["entries"] = []
  let initialHasMore = false

  try {
    const result = await getStream(0, 10)
    initialEntries = result.entries
    initialHasMore = result.hasMore
  } catch {
    // Feed handles empty state
  }

  return (
    <AppShell header="Home">
      <Feed
        initialEntries={initialEntries}
        initialHasMore={initialHasMore}
        showCompose={true}
      />
    </AppShell>
  )
}
