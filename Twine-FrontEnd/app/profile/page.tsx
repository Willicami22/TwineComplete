import { getSession, getAccessToken } from "@/lib/auth"
import { redirect } from "next/navigation"
import { getMe, getPostsByUser } from "@/lib/api"
import AppShell from "@/components/layout/AppShell"
import ProfileView from "@/components/profile/ProfileView"
import type { StreamEntry, PostResponse } from "@/lib/types"

export default async function ProfilePage() {
  const session = await getSession()
  if (!session) {
    redirect("/auth/login")
  }

  let user = null
  let posts: StreamEntry[] = []

  try {
    const { token: accessToken } = await getAccessToken()
    if (accessToken) {
      user = await getMe(accessToken)
      const rawPosts = await getPostsByUser(user.id, accessToken)
      // Transform PostResponse[] → StreamEntry[] filling in user data
      posts = (rawPosts as unknown as PostResponse[]).map((p) => ({
        postId: p.postId,
        postContent: p.content,
        date: p.date,
        likeCount: p.likeCount,
        commentCount: p.commentCount,
        files: [],
        userId: p.userId,
        username: user!.username,
        avatarUrl: user!.avatarUrl,
      }))
    }
  } catch {
    // Show fallback from Auth0 session data
  }

  // Fallback to Auth0 session data if API call failed
  const displayUser = user ?? {
    id: session.user.sub ?? "",
    username:
      (session.user.nickname as string) ??
      (session.user.name as string) ??
      "Unknown",
    email: (session.user.email as string) ?? "",
    avatarUrl: (session.user.picture as string) ?? null,
    createdAt: "",
  }

  return (
    <AppShell>
      <ProfileView user={displayUser} posts={posts} />
    </AppShell>
  )
}
