import { NextResponse } from "next/server"
import { getAccessToken } from "@/lib/auth"

/**
 * GET /api/auth/token
 * Returns the current user's Auth0 access token so client components
 * can attach it as a Bearer token on API calls.
 * The token is fetched from the server-side session — never from localStorage.
 */
export async function GET() {
  try {
    const { token } = await getAccessToken()
    return NextResponse.json({ token })
  } catch {
    return NextResponse.json({ token: null }, { status: 401 })
  }
}
