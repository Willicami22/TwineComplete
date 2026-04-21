import type {
  StreamEntry,
  StreamPageResponse,
  PostResponse,
  UserResponse,
  CommentEntry,
} from "./types"

const BASE_URL =
  process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080"

// ---------------------------------------------------------------------------
// Generic fetch helper
// ---------------------------------------------------------------------------
async function apiFetch<T>(
  path: string,
  options: RequestInit & { token?: string } = {}
): Promise<T> {
  const { token, ...rest } = options
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
    ...(rest.headers as Record<string, string>),
  }
  if (token) {
    headers["Authorization"] = `Bearer ${token}`
  }

  const res = await fetch(`${BASE_URL}${path}`, {
    ...rest,
    headers,
  })

  if (!res.ok) {
    let errorBody: { error?: string | string[]; message?: string } = {}
    try {
      errorBody = await res.json()
    } catch {
      // ignore parse errors
    }
    const message =
      errorBody.error ?? errorBody.message ?? `HTTP ${res.status}`
    const err = new Error(
      Array.isArray(message) ? message.join(", ") : String(message)
    )
    ;(err as Error & { status: number }).status = res.status
    throw err
  }

  // 204 No Content
  if (res.status === 204) return undefined as T
  return res.json()
}

// ---------------------------------------------------------------------------
// Stream / Feed
// ---------------------------------------------------------------------------
export async function getStream(
  page = 0,
  size = 10
): Promise<{ entries: StreamEntry[]; hasMore: boolean }> {
  const data = await apiFetch<StreamPageResponse>(
    `/api/stream?page=${page}&size=${size}`
  )
  // Support both paginated shapes from the backend
  const entries = data.data ?? data.content ?? []
  const hasMore =
    data.hasMore ??
    (data.totalPages != null && data.number != null
      ? data.number + 1 < data.totalPages
      : false)
  return { entries, hasMore }
}

// ---------------------------------------------------------------------------
// Users
// ---------------------------------------------------------------------------
export async function getMe(token: string): Promise<UserResponse> {
  return apiFetch<UserResponse>("/api/me", { token })
}

export async function getUserById(
  id: string,
  token: string
): Promise<UserResponse> {
  return apiFetch<UserResponse>(`/api/users/${id}`, { token })
}

export async function syncUser(
  token: string,
  profile: { sub: string; name?: string; email?: string; picture?: string }
): Promise<UserResponse> {
  return apiFetch<UserResponse>("/api/users/sync", {
    method: "POST",
    token,
    body: JSON.stringify({
      id: profile.sub,
      username: profile.name ?? profile.email?.split("@")[0] ?? "user",
      email: profile.email,
      avatarUrl: profile.picture,
    }),
  })
}

// ---------------------------------------------------------------------------
// Posts
// ---------------------------------------------------------------------------
export async function createPost(
  token: string,
  payload: { postContent: string; files?: { url: string; type: string }[] }
): Promise<PostResponse> {
  return apiFetch<PostResponse>("/api/posts", {
    method: "POST",
    token,
    body: JSON.stringify(payload),
  })
}

export async function getPostById(id: string): Promise<PostResponse> {
  return apiFetch<PostResponse>(`/api/posts/${id}`)
}

export async function getPostsByUser(userId: string, token?: string): Promise<PostResponse[]> {
  return apiFetch<PostResponse[]>(`/api/posts/user/${encodeURIComponent(userId)}`, { token })
}

export async function updatePost(
  token: string,
  id: string,
  payload: { postContent: string; files?: { url: string; type: string }[] }
): Promise<PostResponse> {
  return apiFetch<PostResponse>(`/api/posts/${id}`, {
    method: "PUT",
    token,
    body: JSON.stringify(payload),
  })
}

export async function deletePost(token: string, id: string): Promise<void> {
  return apiFetch<void>(`/api/posts/${id}`, { method: "DELETE", token })
}

// ---------------------------------------------------------------------------
// Likes
// ---------------------------------------------------------------------------
export async function likePost(token: string, postId: string): Promise<void> {
  return apiFetch<void>(`/api/posts/${postId}/like`, {
    method: "POST",
    token,
  })
}

export async function unlikePost(token: string, postId: string): Promise<void> {
  return apiFetch<void>(`/api/posts/${postId}/like`, {
    method: "DELETE",
    token,
  })
}

// ---------------------------------------------------------------------------
// Comments
// ---------------------------------------------------------------------------
export async function getComments(postId: string): Promise<CommentEntry[]> {
  return apiFetch<CommentEntry[]>(`/api/posts/${postId}/comments`)
}

export async function commentOnPost(
  token: string,
  postId: string,
  content: string
): Promise<void> {
  return apiFetch<void>(`/api/posts/${postId}/comments`, {
    method: "POST",
    token,
    body: JSON.stringify({ content }),
  })
}

// ---------------------------------------------------------------------------
// Reposts
// ---------------------------------------------------------------------------
export async function repostPost(
  token: string,
  postId: string
): Promise<void> {
  return apiFetch<void>(`/api/posts/${postId}/repost`, {
    method: "POST",
    token,
    body: JSON.stringify({ postContent: "" }),
  })
}
