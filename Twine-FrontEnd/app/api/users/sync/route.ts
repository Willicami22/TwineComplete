import { NextResponse } from "next/server"
import { getSession, getAccessToken } from "@/lib/auth"
import { syncUser } from "@/lib/api"

/**
 * POST /api/users/sync
 * Called after login to sync the Auth0 user profile with the backend.
 */
export async function POST() {
  try {
    const session = await getSession()
    if (!session) {
      return NextResponse.json({ error: "Unauthorized" }, { status: 401 })
    }

    const { token: accessToken } = await getAccessToken()
    if (!accessToken) {
      return NextResponse.json({ error: "No access token" }, { status: 401 })
    }

    const user = await syncUser(accessToken, {
      sub: session.user.sub,
      name: (session.user.nickname ?? session.user.name) as string | undefined,
      email: session.user.email,
      picture: session.user.picture,
    })

    return NextResponse.json(user)
  } catch (err: unknown) {
    const message = err instanceof Error ? err.message : "Sync failed"
    return NextResponse.json({ error: message }, { status: 500 })
  }
}
