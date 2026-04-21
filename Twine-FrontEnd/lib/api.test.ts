import { describe, it, expect, vi, beforeEach } from "vitest"
import {
  getStream,
  getMe,
  getUserById,
  syncUser,
  createPost,
  getPostById,
  getPostsByUser,
  updatePost,
  deletePost,
  likePost,
  unlikePost,
  getComments,
  commentOnPost,
  repostPost,
} from "./api"

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

const BASE_URL = "http://localhost:8080"

function mockOk(body: unknown, status = 200) {
  return {
    ok: true,
    status,
    json: () => Promise.resolve(body),
  } as Response
}

function mockError(status: number, body: unknown = {}) {
  return {
    ok: false,
    status,
    json: () => Promise.resolve(body),
  } as Response
}

function mockErrorNoJson(status: number) {
  return {
    ok: false,
    status,
    json: () => Promise.reject(new SyntaxError("Unexpected end of JSON")),
  } as Response
}

const mockFetch = vi.fn<typeof fetch>()

beforeEach(() => {
  mockFetch.mockReset()
  vi.stubGlobal("fetch", mockFetch)
})

// ---------------------------------------------------------------------------
// getStream
// ---------------------------------------------------------------------------

describe("getStream", () => {
  it("returns entries from Spring Page content field with hasMore derived from pagination", async () => {
    const entry = { postId: "p1", postContent: "Hi", date: "2024-01-01", likeCount: 5, commentCount: 0, files: [], userId: "u1", username: "alice", avatarUrl: null }
    mockFetch.mockResolvedValueOnce(mockOk({ content: [entry], totalPages: 3, number: 1 }))

    const result = await getStream(1, 10)

    expect(result.entries).toHaveLength(1)
    expect(result.entries[0].postId).toBe("p1")
    expect(result.hasMore).toBe(true) // page 1 of 3 → more pages
  })

  it("returns hasMore=false when on last page", async () => {
    const entry = { postId: "p2", postContent: "Bye", date: "2024-01-01", likeCount: 0, commentCount: 0, files: [], userId: "u2", username: "bob", avatarUrl: null }
    mockFetch.mockResolvedValueOnce(mockOk({ content: [entry], totalPages: 2, number: 1 }))

    const result = await getStream(1, 10)

    expect(result.hasMore).toBe(false) // page 1, totalPages 2 → 1+1 = 2 = totalPages
  })

  it("returns entries from data field and uses hasMore flag directly", async () => {
    const entry = { postId: "p3", postContent: "Data", date: "2024-01-01", likeCount: 1, commentCount: 2, files: [], userId: "u3", username: "carol", avatarUrl: "https://pic.com" }
    mockFetch.mockResolvedValueOnce(mockOk({ data: [entry], hasMore: true }))

    const result = await getStream(0, 10)

    expect(result.entries).toHaveLength(1)
    expect(result.hasMore).toBe(true)
  })

  it("returns empty entries when neither content nor data is present", async () => {
    mockFetch.mockResolvedValueOnce(mockOk({ hasMore: false }))

    const result = await getStream()

    expect(result.entries).toEqual([])
    expect(result.hasMore).toBe(false)
  })

  it("uses default page=0 and size=10", async () => {
    mockFetch.mockResolvedValueOnce(mockOk({ content: [], totalPages: 0, number: 0 }))

    await getStream()

    expect(mockFetch).toHaveBeenCalledWith(
      `${BASE_URL}/api/stream?page=0&size=10`,
      expect.any(Object)
    )
  })

  it("passes custom page and size in query params", async () => {
    mockFetch.mockResolvedValueOnce(mockOk({ content: [], totalPages: 0, number: 0 }))

    await getStream(3, 5)

    expect(mockFetch).toHaveBeenCalledWith(
      `${BASE_URL}/api/stream?page=3&size=5`,
      expect.any(Object)
    )
  })
})

// ---------------------------------------------------------------------------
// getMe
// ---------------------------------------------------------------------------

describe("getMe", () => {
  const userResponse = { id: "u1", username: "alice", email: "alice@ex.com", avatarUrl: null, createdAt: "2024-01-01T00:00:00Z" }

  it("calls /api/me with Authorization header", async () => {
    mockFetch.mockResolvedValueOnce(mockOk(userResponse))

    const result = await getMe("my-token")

    expect(mockFetch).toHaveBeenCalledWith(
      `${BASE_URL}/api/me`,
      expect.objectContaining({
        headers: expect.objectContaining({ Authorization: "Bearer my-token" }),
      })
    )
    expect(result.username).toBe("alice")
  })

  it("throws on 401 response", async () => {
    mockFetch.mockResolvedValueOnce(mockError(401, { message: "Unauthorized" }))

    await expect(getMe("bad-token")).rejects.toThrow("Unauthorized")
  })
})

// ---------------------------------------------------------------------------
// getUserById
// ---------------------------------------------------------------------------

describe("getUserById", () => {
  it("calls /api/users/{id} with token", async () => {
    const user = { id: "u2", username: "bob", email: "bob@ex.com", avatarUrl: null, createdAt: "" }
    mockFetch.mockResolvedValueOnce(mockOk(user))

    const result = await getUserById("u2", "token")

    expect(mockFetch).toHaveBeenCalledWith(
      `${BASE_URL}/api/users/u2`,
      expect.objectContaining({ headers: expect.objectContaining({ Authorization: "Bearer token" }) })
    )
    expect(result.id).toBe("u2")
  })
})

// ---------------------------------------------------------------------------
// syncUser
// ---------------------------------------------------------------------------

describe("syncUser", () => {
  it("sends POST with user profile data", async () => {
    const user = { id: "u1", username: "alice", email: "alice@ex.com", avatarUrl: null, createdAt: "" }
    mockFetch.mockResolvedValueOnce(mockOk(user))

    const result = await syncUser("token", {
      sub: "auth0|u1",
      name: "alice",
      email: "alice@ex.com",
      picture: "https://pic.com/alice.jpg",
    })

    expect(mockFetch).toHaveBeenCalledWith(
      `${BASE_URL}/api/users/sync`,
      expect.objectContaining({
        method: "POST",
        body: JSON.stringify({
          id: "auth0|u1",
          username: "alice",
          email: "alice@ex.com",
          avatarUrl: "https://pic.com/alice.jpg",
        }),
      })
    )
    expect(result.username).toBe("alice")
  })

  it("falls back to email prefix when name is absent", async () => {
    const user = { id: "u1", username: "testuser", email: "testuser@ex.com", avatarUrl: null, createdAt: "" }
    mockFetch.mockResolvedValueOnce(mockOk(user))

    await syncUser("token", { sub: "auth0|u1", email: "testuser@ex.com" })

    expect(mockFetch).toHaveBeenCalledWith(
      expect.any(String),
      expect.objectContaining({
        body: expect.stringContaining('"username":"testuser"'),
      })
    )
  })
})

// ---------------------------------------------------------------------------
// createPost
// ---------------------------------------------------------------------------

describe("createPost", () => {
  it("sends POST to /api/posts with token and body", async () => {
    const post = { postId: "p1", userId: "u1", content: "Hello", date: "2024-01-01", likeCount: 0, commentCount: 0 }
    mockFetch.mockResolvedValueOnce(mockOk(post))

    const result = await createPost("token", { postContent: "Hello" })

    expect(mockFetch).toHaveBeenCalledWith(
      `${BASE_URL}/api/posts`,
      expect.objectContaining({
        method: "POST",
        headers: expect.objectContaining({ Authorization: "Bearer token" }),
        body: JSON.stringify({ postContent: "Hello" }),
      })
    )
    expect(result.postId).toBe("p1")
  })

  it("includes files in request body when provided", async () => {
    const post = { postId: "p2", userId: "u1", content: "With media", date: "", likeCount: 0, commentCount: 0 }
    mockFetch.mockResolvedValueOnce(mockOk(post))

    await createPost("token", { postContent: "With media", files: [{ url: "https://img.com/a.jpg", type: "image" }] })

    expect(mockFetch).toHaveBeenCalledWith(
      expect.any(String),
      expect.objectContaining({
        body: JSON.stringify({ postContent: "With media", files: [{ url: "https://img.com/a.jpg", type: "image" }] }),
      })
    )
  })
})

// ---------------------------------------------------------------------------
// getPostById
// ---------------------------------------------------------------------------

describe("getPostById", () => {
  it("calls /api/posts/{id} without auth", async () => {
    const post = { postId: "p1", userId: "u1", content: "Hello", date: "", likeCount: 0, commentCount: 0 }
    mockFetch.mockResolvedValueOnce(mockOk(post))

    const result = await getPostById("p1")

    expect(mockFetch).toHaveBeenCalledWith(`${BASE_URL}/api/posts/p1`, expect.any(Object))
    expect(result.postId).toBe("p1")
  })

  it("throws on 404", async () => {
    mockFetch.mockResolvedValueOnce(mockError(404, { message: "Not found" }))

    await expect(getPostById("missing")).rejects.toThrow("Not found")
  })
})

// ---------------------------------------------------------------------------
// getPostsByUser
// ---------------------------------------------------------------------------

describe("getPostsByUser", () => {
  it("calls /api/posts/user/{userId} with encoded userId", async () => {
    mockFetch.mockResolvedValueOnce(mockOk([]))

    await getPostsByUser("auth0|user1", "token")

    expect(mockFetch).toHaveBeenCalledWith(
      `${BASE_URL}/api/posts/user/${encodeURIComponent("auth0|user1")}`,
      expect.any(Object)
    )
  })

  it("returns array of posts", async () => {
    const posts = [
      { postId: "p1", userId: "u1", content: "A", date: "", likeCount: 0, commentCount: 0 },
      { postId: "p2", userId: "u1", content: "B", date: "", likeCount: 2, commentCount: 1 },
    ]
    mockFetch.mockResolvedValueOnce(mockOk(posts))

    const result = await getPostsByUser("u1")

    expect(result).toHaveLength(2)
    expect(result[0].postId).toBe("p1")
  })
})

// ---------------------------------------------------------------------------
// updatePost
// ---------------------------------------------------------------------------

describe("updatePost", () => {
  it("sends PUT to /api/posts/{id} with token and body", async () => {
    const post = { postId: "p1", userId: "u1", content: "Updated", date: "", likeCount: 0, commentCount: 0 }
    mockFetch.mockResolvedValueOnce(mockOk(post))

    const result = await updatePost("token", "p1", { postContent: "Updated" })

    expect(mockFetch).toHaveBeenCalledWith(
      `${BASE_URL}/api/posts/p1`,
      expect.objectContaining({
        method: "PUT",
        body: JSON.stringify({ postContent: "Updated" }),
      })
    )
    expect(result.content).toBe("Updated")
  })
})

// ---------------------------------------------------------------------------
// deletePost
// ---------------------------------------------------------------------------

describe("deletePost", () => {
  it("sends DELETE request with token", async () => {
    mockFetch.mockResolvedValueOnce(mockOk(null, 204))

    await deletePost("token", "p1")

    expect(mockFetch).toHaveBeenCalledWith(
      `${BASE_URL}/api/posts/p1`,
      expect.objectContaining({
        method: "DELETE",
        headers: expect.objectContaining({ Authorization: "Bearer token" }),
      })
    )
  })

  it("throws 403 when user is not post owner", async () => {
    mockFetch.mockResolvedValueOnce(mockError(403, { error: "Forbidden" }))

    await expect(deletePost("token", "p1")).rejects.toThrow("Forbidden")
  })
})

// ---------------------------------------------------------------------------
// likePost
// ---------------------------------------------------------------------------

describe("likePost", () => {
  it("sends POST to /api/posts/{id}/like", async () => {
    mockFetch.mockResolvedValueOnce(mockOk(null, 204))

    await likePost("token", "p1")

    expect(mockFetch).toHaveBeenCalledWith(
      `${BASE_URL}/api/posts/p1/like`,
      expect.objectContaining({ method: "POST" })
    )
  })
})

// ---------------------------------------------------------------------------
// unlikePost
// ---------------------------------------------------------------------------

describe("unlikePost", () => {
  it("sends DELETE to /api/posts/{id}/like", async () => {
    mockFetch.mockResolvedValueOnce(mockOk(null, 204))

    await unlikePost("token", "p1")

    expect(mockFetch).toHaveBeenCalledWith(
      `${BASE_URL}/api/posts/p1/like`,
      expect.objectContaining({ method: "DELETE" })
    )
  })
})

// ---------------------------------------------------------------------------
// getComments
// ---------------------------------------------------------------------------

describe("getComments", () => {
  it("fetches and returns comments for a post", async () => {
    const comments = [
      { commentId: "c1", userId: "u2", content: "Nice!", date: "2024-01-01" },
      { commentId: "c2", userId: "u3", content: "Agree!", date: "2024-01-02" },
    ]
    mockFetch.mockResolvedValueOnce(mockOk(comments))

    const result = await getComments("p1")

    expect(result).toHaveLength(2)
    expect(result[0].content).toBe("Nice!")
    expect(result[1].commentId).toBe("c2")
  })

  it("calls correct endpoint without auth header", async () => {
    mockFetch.mockResolvedValueOnce(mockOk([]))

    await getComments("p1")

    const [url, opts] = mockFetch.mock.calls[0] as [string, RequestInit & { headers: Record<string, string> }]
    expect(url).toBe(`${BASE_URL}/api/posts/p1/comments`)
    expect(opts.headers?.Authorization).toBeUndefined()
  })
})

// ---------------------------------------------------------------------------
// commentOnPost
// ---------------------------------------------------------------------------

describe("commentOnPost", () => {
  it("sends POST with comment content", async () => {
    mockFetch.mockResolvedValueOnce(mockOk(null, 204))

    await commentOnPost("token", "p1", "Great post!")

    expect(mockFetch).toHaveBeenCalledWith(
      `${BASE_URL}/api/posts/p1/comments`,
      expect.objectContaining({
        method: "POST",
        body: JSON.stringify({ content: "Great post!" }),
        headers: expect.objectContaining({ Authorization: "Bearer token" }),
      })
    )
  })
})

// ---------------------------------------------------------------------------
// repostPost
// ---------------------------------------------------------------------------

describe("repostPost", () => {
  it("sends POST to /api/posts/{id}/repost with empty content", async () => {
    mockFetch.mockResolvedValueOnce(mockOk(null, 204))

    await repostPost("token", "p1")

    expect(mockFetch).toHaveBeenCalledWith(
      `${BASE_URL}/api/posts/p1/repost`,
      expect.objectContaining({
        method: "POST",
        body: JSON.stringify({ postContent: "" }),
      })
    )
  })
})

// ---------------------------------------------------------------------------
// apiFetch — shared error handling
// ---------------------------------------------------------------------------

describe("apiFetch error handling", () => {
  it("throws error with message from response.message", async () => {
    mockFetch.mockResolvedValueOnce(mockError(404, { message: "Post not found" }))

    await expect(getPostById("missing")).rejects.toThrow("Post not found")
  })

  it("throws error with message from response.error string", async () => {
    mockFetch.mockResolvedValueOnce(mockError(400, { error: "Invalid input" }))

    await expect(getMe("token")).rejects.toThrow("Invalid input")
  })

  it("joins array of error strings", async () => {
    mockFetch.mockResolvedValueOnce(mockError(400, { error: ["username: must not be blank", "email: must be valid"] }))

    await expect(getMe("token")).rejects.toThrow("username: must not be blank, email: must be valid")
  })

  it("falls back to HTTP status text when body is not JSON", async () => {
    mockFetch.mockResolvedValueOnce(mockErrorNoJson(500))

    await expect(getMe("token")).rejects.toThrow("HTTP 500")
  })

  it("sets status property on thrown error", async () => {
    mockFetch.mockResolvedValueOnce(mockError(403, { message: "Forbidden" }))

    const err = await getMe("token").catch((e: Error & { status?: number }) => e)
    expect((err as Error & { status: number }).status).toBe(403)
  })

  it("returns undefined for 204 No Content", async () => {
    mockFetch.mockResolvedValueOnce({ ok: true, status: 204, json: vi.fn() } as unknown as Response)

    const result = await deletePost("token", "p1")

    expect(result).toBeUndefined()
  })

  it("sends Content-Type application/json header on all requests", async () => {
    mockFetch.mockResolvedValueOnce(mockOk([]))

    await getComments("p1")

    expect(mockFetch).toHaveBeenCalledWith(
      expect.any(String),
      expect.objectContaining({
        headers: expect.objectContaining({ "Content-Type": "application/json" }),
      })
    )
  })
})
