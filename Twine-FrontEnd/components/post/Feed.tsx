"use client"

import { useState, useCallback } from "react"
import { RefreshCw } from "lucide-react"
import PostCard from "./PostCard"
import ComposeBox from "./ComposeBox"
import type { StreamEntry } from "@/lib/types"
import { getStream } from "@/lib/api"

interface FeedProps {
  initialEntries: StreamEntry[]
  initialHasMore: boolean
  showCompose?: boolean
}

function PostSkeleton() {
  return (
    <div className="border-b border-[#2f3336] px-4 py-3 animate-pulse">
      <div className="flex gap-3">
        <div className="w-10 h-10 rounded-full bg-[#2f3336] flex-shrink-0" />
        <div className="flex-1 space-y-2">
          <div className="h-3 bg-[#2f3336] rounded w-1/3" />
          <div className="h-3 bg-[#2f3336] rounded w-full" />
          <div className="h-3 bg-[#2f3336] rounded w-2/3" />
        </div>
      </div>
    </div>
  )
}

export default function Feed({
  initialEntries,
  initialHasMore,
  showCompose = false,
}: FeedProps) {
  const [entries, setEntries] = useState<StreamEntry[]>(initialEntries)
  const [hasMore, setHasMore] = useState(initialHasMore)
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const loadMore = useCallback(async () => {
    if (loading || !hasMore) return
    setLoading(true)
    setError(null)
    try {
      const nextPage = page + 1
      const { entries: newEntries, hasMore: newHasMore } = await getStream(nextPage)
      setEntries((prev) => {
        const existingIds = new Set(prev.map((e) => e.postId))
        const deduplicated = newEntries.filter((e) => !existingIds.has(e.postId))
        return [...prev, ...deduplicated]
      })
      setHasMore(newHasMore)
      setPage(nextPage)
    } catch {
      setError("Could not load more posts. Please try again.")
    } finally {
      setLoading(false)
    }
  }, [loading, hasMore, page])

  function handleNewPost(post: StreamEntry) {
    setEntries((prev) => [post, ...prev])
  }

  function handleDeleted(postId: string) {
    setEntries((prev) => prev.filter((e) => e.postId !== postId))
  }

  function handleUpdated(postId: string, newContent: string) {
    setEntries((prev) =>
      prev.map((e) =>
        e.postId === postId ? { ...e, postContent: newContent } : e
      )
    )
  }

  return (
    <div>
      {showCompose && <ComposeBox onNewPost={handleNewPost} />}

      {entries.length === 0 && !loading ? (
        <div className="flex flex-col items-center justify-center py-20 text-center px-4">
          <p className="text-[#71767b] text-lg">No posts yet.</p>
          <p className="text-[#71767b] text-sm mt-1">Be the first to post!</p>
        </div>
      ) : (
        entries.map((entry) => (
          <PostCard
            key={entry.postId}
            {...entry}
            onDeleted={handleDeleted}
            onUpdated={handleUpdated}
          />
        ))
      )}

      {/* Loading skeletons */}
      {loading && (
        <>
          <PostSkeleton />
          <PostSkeleton />
          <PostSkeleton />
        </>
      )}

      {/* Error state */}
      {error && (
        <div className="flex flex-col items-center gap-3 py-8">
          <p className="text-[#71767b] text-sm">{error}</p>
          <button
            onClick={loadMore}
            className="flex items-center gap-2 px-4 py-2 rounded-full border border-[#2f3336] text-[#1d9bf0] hover:bg-[#1d9bf0]/10 transition-colors text-sm"
          >
            <RefreshCw size={14} />
            Retry
          </button>
        </div>
      )}

      {/* Load more button */}
      {hasMore && !loading && !error && (
        <div className="flex justify-center py-6">
          <button
            onClick={loadMore}
            className="px-6 py-2 rounded-full border border-[#2f3336] text-[#1d9bf0] hover:bg-[#1d9bf0]/10 transition-colors text-sm font-medium"
          >
            Load more
          </button>
        </div>
      )}
    </div>
  )
}
