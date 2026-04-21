import { Auth0Client } from "@auth0/nextjs-auth0/server"
import { NextResponse } from "next/server"
import { syncUser } from "@/lib/api"

export const auth0 = new Auth0Client({
  authorizationParameters: {
    audience: process.env.AUTH0_AUDIENCE,
  },
  async onCallback(error, ctx, session) {
    if (error) {
      return NextResponse.redirect(
        new URL(`/?error=${encodeURIComponent(error.message)}`, ctx.appBaseUrl ?? "http://localhost:3000")
      )
    }
    if (session?.tokenSet.accessToken) {
      try {
        await syncUser(session.tokenSet.accessToken, {
          sub: session.user.sub,
          name: (session.user.nickname ?? session.user.name) as string | undefined,
          email: session.user.email as string | undefined,
          picture: session.user.picture as string | undefined,
        })
      } catch {
        // non-fatal
      }
    }
    return NextResponse.redirect(
      new URL(ctx.returnTo ?? "/", ctx.appBaseUrl ?? "http://localhost:3000")
    )
  },
})
