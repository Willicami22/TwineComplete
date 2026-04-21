export type StreamEntry = {
  postId: string
  postContent: string
  date: string
  likeCount: number
  commentCount: number
  files: { url: string; type: string }[]
  userId: string
  username: string
  avatarUrl: string | null
}

export type PostResponse = {
  postId: string
  userId: string
  content: string
  date: string
  likeCount: number
  commentCount: number
}

export type UserResponse = {
  id: string
  username: string
  email: string
  avatarUrl: string | null
  createdAt: string
}

export type StreamPageResponse = {
  data: StreamEntry[]
  nextCursor?: string
  hasMore: boolean
  // offset-based pagination fallback
  content?: StreamEntry[]
  totalPages?: number
  number?: number
}

export type CommentEntry = {
  commentId: string
  userId: string
  content: string
  date: string
}

export type ApiError = {
  error: string | string[]
  status: number
}
