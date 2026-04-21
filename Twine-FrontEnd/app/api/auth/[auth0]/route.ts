import { NextRequest, NextResponse } from "next/server"

// Auth0 v4 routes moved from /api/auth/* to /auth/*
// This redirects legacy URLs for backward compatibility.
export async function GET(
  req: NextRequest,
  { params }: { params: Promise<{ auth0: string }> }
) {
  const { auth0 } = await params
  const url = req.nextUrl.clone()
  url.pathname = `/auth/${auth0}`
  return NextResponse.redirect(url)
}
