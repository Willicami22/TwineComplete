"use client"

import { useState } from "react"
import { formatDistanceToNow } from "date-fns"
import {
  Heart,
  MessageCircle,
  Repeat2,
  MoreHorizontal,
  Pencil,
  Trash2,
  X,
  Check,
} from "lucide-react"
import { toast } from "sonner"
import { useUser } from "@auth0/nextjs-auth0/client"
import { likePost, unlikePost, commentOnPost, repostPost, deletePost, updatePost, getComments } from "@/lib/api"
import type { StreamEntry, CommentEntry } from "@/lib/types"
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu"
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from "@/components/ui/alert-dialog"

interface PostCardProps extends StreamEntry {
  onDeleted?: (postId: string) => void
  onUpdated?: (postId: string, newContent: string) => void
}

function Avatar({
  avatarUrl,
  username,
}: {
  avatarUrl: string | null
  username: string
}) {
  const initials = (username ?? "")
    .split(/[\s_@]/)
    .slice(0, 2)
    .map((w) => w[0]?.toUpperCase() ?? "")
    .join("")

  if (avatarUrl) {
    return (
      <img
        src={avatarUrl}
        alt={`${username}'s avatar`}
        className="w-10 h-10 rounded-full object-cover flex-shrink-0"
      />
    )
  }
  return (
    <div className="w-10 h-10 rounded-full bg-[#1d9bf0] flex items-center justify-center flex-shrink-0 text-white font-semibold text-sm select-none">
      {initials || "?"}
    </div>
  )
}

export default function PostCard({
  postId,
  postContent,
  date,
  likeCount,
  commentCount,
  userId,
  username,
  avatarUrl,
  files,
  onDeleted,
  onUpdated,
}: PostCardProps) {
  const { user } = useUser()
  const isAuthor = user?.sub === userId

  // Like state
  const [liked, setLiked] = useState(false)
  const [localLikeCount, setLocalLikeCount] = useState(likeCount)
  const [likeLoading, setLikeLoading] = useState(false)

  // Repost state
  const [reposted, setReposted] = useState(false)

  // Comment state
  const [commentOpen, setCommentOpen] = useState(false)
  const [commentText, setCommentText] = useState("")
  const [commentSubmitting, setCommentSubmitting] = useState(false)
  const [comments, setComments] = useState<CommentEntry[]>([])
  const [commentsLoading, setCommentsLoading] = useState(false)
  const [localCommentCount, setLocalCommentCount] = useState(commentCount)

  // Edit state
  const [editing, setEditing] = useState(false)
  const [editContent, setEditContent] = useState(postContent)
  const [displayContent, setDisplayContent] = useState(postContent)
  const [editSubmitting, setEditSubmitting] = useState(false)

  // Delete dialog
  const [deleteOpen, setDeleteOpen] = useState(false)

  const relativeTime = (() => {
    try {
      return formatDistanceToNow(new Date(date), { addSuffix: true })
    } catch {
      return ""
    }
  })()

  async function getToken(): Promise<string | null> {
    try {
      const res = await fetch("/api/auth/token")
      if (!res.ok) return null
      const data = await res.json()
      return data.token ?? null
    } catch {
      return null
    }
  }

  async function handleLike() {
    if (!user) {
      toast.error("Sign in to like posts")
      return
    }
    setLikeLoading(true)
    const prevLiked = liked
    const prevCount = localLikeCount
    setLiked(!liked)
    setLocalLikeCount(liked ? prevCount - 1 : prevCount + 1)
    try {
      const token = await getToken()
      if (!token) throw new Error("No token")
      if (prevLiked) {
        await unlikePost(token, postId)
      } else {
        await likePost(token, postId)
      }
    } catch {
      setLiked(prevLiked)
      setLocalLikeCount(prevCount)
      toast.error("Failed to update like")
    } finally {
      setLikeLoading(false)
    }
  }

  async function handleRepost() {
    if (!user) {
      toast.error("Sign in to repost")
      return
    }
    try {
      const token = await getToken()
      if (!token) throw new Error("No token")
      await repostPost(token, postId)
      setReposted(true)
      toast.success("Reposted!")
    } catch {
      toast.error("Failed to repost")
    }
  }

  async function fetchComments() {
    setCommentsLoading(true)
    try {
      const data = await getComments(postId)
      setComments(data)
    } catch {
      // silently ignore
    } finally {
      setCommentsLoading(false)
    }
  }

  async function handleToggleComments() {
    if (!user) {
      toast.error("Sign in to reply")
      return
    }
    const next = !commentOpen
    setCommentOpen(next)
    if (next && comments.length === 0) {
      await fetchComments()
    }
  }

  async function handleComment() {
    if (!commentText.trim()) return
    setCommentSubmitting(true)
    try {
      const token = await getToken()
      if (!token) throw new Error("No token")
      await commentOnPost(token, postId, commentText.trim())
      const optimistic: CommentEntry = {
        commentId: `temp-${Date.now()}`,
        userId: user?.sub ?? "",
        content: commentText.trim(),
        date: new Date().toISOString(),
      }
      setComments((prev) => [...prev, optimistic])
      setLocalCommentCount((c) => c + 1)
      setCommentText("")
      toast.success("Reply posted!")
    } catch {
      toast.error("Failed to post reply")
    } finally {
      setCommentSubmitting(false)
    }
  }

  async function handleEdit() {
    if (!editContent.trim() || editContent.length > 140) return
    setEditSubmitting(true)
    try {
      const token = await getToken()
      if (!token) throw new Error("No token")
      await updatePost(token, postId, { postContent: editContent.trim() })
      setDisplayContent(editContent.trim())
      setEditing(false)
      onUpdated?.(postId, editContent.trim())
      toast.success("Post updated!")
    } catch {
      toast.error("Failed to update post")
    } finally {
      setEditSubmitting(false)
    }
  }

  async function handleDelete() {
    try {
      const token = await getToken()
      if (!token) throw new Error("No token")
      await deletePost(token, postId)
      onDeleted?.(postId)
      toast.success("Post deleted")
    } catch {
      toast.error("Failed to delete post")
    } finally {
      setDeleteOpen(false)
    }
  }

  return (
    <>
      <article className="border-b border-[#2f3336] px-4 py-3 hover:bg-[#0a0a0a] transition-colors">
        <div className="flex gap-3">
          <Avatar avatarUrl={avatarUrl} username={username} />

          <div className="flex-1 min-w-0">
            {/* Header */}
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-1 flex-wrap">
                <span className="font-bold text-foreground text-sm truncate">
                  {username}
                </span>
                {relativeTime && (
                  <>
                    <span className="text-[#71767b] text-sm">·</span>
                    <span className="text-[#71767b] text-sm">{relativeTime}</span>
                  </>
                )}
              </div>
              {isAuthor && !editing && (
                <DropdownMenu>
                  <DropdownMenuTrigger asChild>
                    <button
                      aria-label="Post options"
                      className="text-[#71767b] hover:text-[#1d9bf0] p-1 rounded-full hover:bg-[#1d9bf0]/10 transition-colors"
                    >
                      <MoreHorizontal size={18} />
                    </button>
                  </DropdownMenuTrigger>
                  <DropdownMenuContent
                    align="end"
                    className="bg-[#0f0f0f] border-[#2f3336]"
                  >
                    <DropdownMenuItem
                      onClick={() => {
                        setEditContent(displayContent)
                        setEditing(true)
                      }}
                      className="text-foreground hover:bg-[#1a1a1a] cursor-pointer gap-2"
                    >
                      <Pencil size={14} />
                      Edit post
                    </DropdownMenuItem>
                    <DropdownMenuItem
                      onClick={() => setDeleteOpen(true)}
                      className="text-[#f4212e] hover:bg-[#1a1a1a] cursor-pointer gap-2"
                    >
                      <Trash2 size={14} />
                      Delete post
                    </DropdownMenuItem>
                  </DropdownMenuContent>
                </DropdownMenu>
              )}
            </div>

            {/* Content */}
            {editing ? (
              <div className="mt-2">
                <textarea
                  value={editContent}
                  onChange={(e) => setEditContent(e.target.value)}
                  rows={3}
                  maxLength={140}
                  className="w-full bg-[#1a1a1a] border border-[#2f3336] rounded-lg px-3 py-2 text-foreground text-sm resize-none focus:outline-none focus:border-[#1d9bf0] leading-relaxed"
                />
                <div className="flex items-center justify-between mt-2">
                  <span
                    className={`text-xs ${
                      140 - editContent.length < 20
                        ? "text-[#f4212e]"
                        : "text-[#71767b]"
                    }`}
                  >
                    {140 - editContent.length}
                  </span>
                  <div className="flex gap-2">
                    <button
                      onClick={() => setEditing(false)}
                      className="p-1.5 rounded-full hover:bg-[#1a1a1a] text-[#71767b] transition-colors"
                      aria-label="Cancel edit"
                    >
                      <X size={16} />
                    </button>
                    <button
                      onClick={handleEdit}
                      disabled={
                        editSubmitting ||
                        !editContent.trim() ||
                        editContent.length > 140
                      }
                      className="p-1.5 rounded-full bg-[#1d9bf0] hover:bg-[#1a8cd8] text-white disabled:opacity-40 transition-colors"
                      aria-label="Save edit"
                    >
                      <Check size={16} />
                    </button>
                  </div>
                </div>
              </div>
            ) : (
              <p className="mt-0.5 text-foreground text-sm leading-relaxed whitespace-pre-wrap break-words">
                {displayContent}
              </p>
            )}

            {/* Images */}
            {files && files.length > 0 && !editing && (
              <div className="mt-3 rounded-2xl overflow-hidden border border-[#2f3336]">
                {files
                  .filter((f) => f.type === "image")
                  .map((f, i) => (
                    <img
                      key={i}
                      src={f.url}
                      alt="Post attachment"
                      className="w-full object-cover max-h-80"
                    />
                  ))}
              </div>
            )}

            {/* Action bar */}
            {!editing && (
              <div className="flex items-center gap-4 mt-3 -ml-1">
                {/* Like */}
                <button
                  onClick={handleLike}
                  disabled={likeLoading}
                  aria-label={liked ? "Unlike" : "Like"}
                  className={`flex items-center gap-1.5 text-sm transition-colors group ${
                    liked
                      ? "text-[#f91880]"
                      : "text-[#71767b] hover:text-[#f91880]"
                  }`}
                >
                  <span className="p-1.5 rounded-full group-hover:bg-[#f91880]/10 transition-colors">
                    <Heart
                      size={17}
                      className={liked ? "fill-current" : ""}
                    />
                  </span>
                  <span>{localLikeCount > 0 ? localLikeCount : ""}</span>
                </button>

                {/* Comment */}
                <button
                  onClick={handleToggleComments}
                  aria-label="Reply"
                  className="flex items-center gap-1.5 text-sm text-[#71767b] hover:text-[#1d9bf0] transition-colors group"
                >
                  <span className="p-1.5 rounded-full group-hover:bg-[#1d9bf0]/10 transition-colors">
                    <MessageCircle size={17} />
                  </span>
                  <span>{localCommentCount > 0 ? localCommentCount : ""}</span>
                </button>

                {/* Repost */}
                <button
                  onClick={handleRepost}
                  aria-label="Repost"
                  className={`flex items-center gap-1.5 text-sm transition-colors group ${
                    reposted
                      ? "text-[#00ba7c]"
                      : "text-[#71767b] hover:text-[#00ba7c]"
                  }`}
                >
                  <span className="p-1.5 rounded-full group-hover:bg-[#00ba7c]/10 transition-colors">
                    <Repeat2 size={17} />
                  </span>
                </button>
              </div>
            )}

            {/* Comments section */}
            {commentOpen && (
              <div className="mt-3 border-t border-[#2f3336] pt-3 space-y-3">
                {/* Existing comments */}
                {commentsLoading ? (
                  <p className="text-xs text-[#71767b]">Loading replies…</p>
                ) : comments.length > 0 ? (
                  <div className="space-y-2">
                    {comments.map((c) => (
                      <div key={c.commentId} className="flex gap-2">
                        <div className="w-7 h-7 rounded-full bg-[#333639] flex items-center justify-center flex-shrink-0 text-white text-xs font-semibold select-none">
                          {c.userId.slice(0, 1).toUpperCase()}
                        </div>
                        <div className="flex-1 min-w-0">
                          <p className="text-xs text-[#71767b] mb-0.5">
                            {new Date(c.date).toLocaleString()}
                          </p>
                          <p className="text-sm text-foreground break-words whitespace-pre-wrap">
                            {c.content}
                          </p>
                        </div>
                      </div>
                    ))}
                  </div>
                ) : null}

                {/* Reply input */}
                <textarea
                  value={commentText}
                  onChange={(e) => setCommentText(e.target.value)}
                  placeholder="Post your reply"
                  rows={2}
                  maxLength={140}
                  className="w-full bg-transparent text-foreground text-sm placeholder:text-[#71767b] resize-none focus:outline-none leading-relaxed"
                />
                <div className="flex items-center justify-between">
                  <span className="text-xs text-[#71767b]">
                    {140 - commentText.length}
                  </span>
                  <button
                    onClick={handleComment}
                    disabled={!commentText.trim() || commentSubmitting}
                    className="px-4 py-1.5 rounded-full bg-[#1d9bf0] hover:bg-[#1a8cd8] text-white text-sm font-semibold disabled:opacity-40 transition-colors"
                  >
                    Reply
                  </button>
                </div>
              </div>
            )}
          </div>
        </div>
      </article>

      {/* Delete confirmation */}
      <AlertDialog open={deleteOpen} onOpenChange={setDeleteOpen}>
        <AlertDialogContent className="bg-[#0f0f0f] border-[#2f3336] text-foreground">
          <AlertDialogHeader>
            <AlertDialogTitle>Delete post?</AlertDialogTitle>
            <AlertDialogDescription className="text-[#71767b]">
              This action cannot be undone. Your post will be permanently deleted.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel className="bg-transparent border-[#2f3336] text-foreground hover:bg-[#1a1a1a]">
              Cancel
            </AlertDialogCancel>
            <AlertDialogAction
              onClick={handleDelete}
              className="bg-[#f4212e] hover:bg-[#cc1a26] text-white border-0"
            >
              Delete
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </>
  )
}
