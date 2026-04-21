import { getStream } from "@/lib/api"
import AppShell from "@/components/layout/AppShell"
import Feed from "@/components/post/Feed"

export const revalidate = 60

export default async function PublicFeedPage() {
  let initialEntries: Awaited<ReturnType<typeof getStream>>["entries"] = []
  let initialHasMore = false

  try {
    const result = await getStream(0, 10)
    initialEntries = result.entries
    initialHasMore = result.hasMore
  } catch {
    // Show empty feed on error; Feed component handles error retry
  }

  return (
    <AppShell header="Home">
      <Feed
        initialEntries={initialEntries}
        initialHasMore={initialHasMore}
        showCompose={false}
      />
    </AppShell>
  )
}
