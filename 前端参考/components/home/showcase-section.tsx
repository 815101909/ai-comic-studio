"use client"

import Image from "next/image"
import { useState } from "react"
import { Play, Eye, Heart } from "lucide-react"

const showcaseItems = [
  {
    id: 1,
    title: "悬崖之上的勇者",
    genre: "奇幻冒险",
    image: "/images/showcase-1.jpg",
    views: "12.3K",
    likes: "2.1K",
    episodes: 8,
  },
  {
    id: 2,
    title: "霓虹暗影",
    genre: "赛博朋克",
    image: "/images/showcase-2.jpg",
    views: "8.7K",
    likes: "1.5K",
    episodes: 12,
  },
  {
    id: 3,
    title: "银发少女的奇遇",
    genre: "魔法幻想",
    image: "/images/showcase-3.jpg",
    views: "15.2K",
    likes: "3.2K",
    episodes: 6,
  },
  {
    id: 4,
    title: "星际战场",
    genre: "科幻战争",
    image: "/images/showcase-4.jpg",
    views: "9.8K",
    likes: "1.8K",
    episodes: 10,
  },
  {
    id: 5,
    title: "雪山剑侠",
    genre: "武侠传奇",
    image: "/images/showcase-5.jpg",
    views: "18.5K",
    likes: "4.1K",
    episodes: 15,
  },
  {
    id: 6,
    title: "蒸汽侦探",
    genre: "蒸汽朋克",
    image: "/images/showcase-6.jpg",
    views: "6.4K",
    likes: "1.2K",
    episodes: 7,
  },
]

export function ShowcaseSection() {
  const [hoveredId, setHoveredId] = useState<number | null>(null)

  return (
    <section id="showcase" className="py-24">
      <div className="mx-auto max-w-7xl px-6">
        <div className="mb-12 text-center">
          <h2 className="mb-4 text-balance text-3xl font-bold text-foreground md:text-4xl">
            精选作品展示
          </h2>
          <p className="mx-auto max-w-lg text-pretty text-muted-foreground">
            探索由AI驱动生成的精彩漫剧作品，每一部都是创意与科技的完美结合
          </p>
        </div>

        <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          {showcaseItems.map((item) => (
            <div
              key={item.id}
              className="group relative cursor-pointer overflow-hidden rounded-xl border border-border/40 bg-card transition-all duration-300 hover:border-primary/40 hover:shadow-lg hover:shadow-primary/5"
              onMouseEnter={() => setHoveredId(item.id)}
              onMouseLeave={() => setHoveredId(null)}
            >
              <div className="relative aspect-[16/10] overflow-hidden">
                <Image
                  src={item.image}
                  alt={item.title}
                  fill
                  className="object-cover transition-transform duration-500 group-hover:scale-105"
                />
                <div className="absolute inset-0 bg-gradient-to-t from-card/90 via-transparent to-transparent" />

                {hoveredId === item.id && (
                  <div className="absolute inset-0 flex items-center justify-center bg-background/40 backdrop-blur-sm transition-all">
                    <div className="flex h-14 w-14 items-center justify-center rounded-full bg-primary/90 text-primary-foreground shadow-lg">
                      <Play className="h-6 w-6 translate-x-0.5" fill="currentColor" />
                    </div>
                  </div>
                )}

                <div className="absolute top-3 left-3">
                  <span className="rounded-md bg-primary/90 px-2.5 py-1 text-xs font-medium text-primary-foreground">
                    {item.genre}
                  </span>
                </div>
                <div className="absolute top-3 right-3">
                  <span className="rounded-md bg-background/70 px-2.5 py-1 text-xs font-medium text-foreground backdrop-blur-sm">
                    {item.episodes} 集
                  </span>
                </div>
              </div>

              <div className="p-4">
                <h3 className="mb-2 text-base font-semibold text-card-foreground">
                  {item.title}
                </h3>
                <div className="flex items-center gap-4 text-xs text-muted-foreground">
                  <span className="flex items-center gap-1">
                    <Eye className="h-3.5 w-3.5" />
                    {item.views}
                  </span>
                  <span className="flex items-center gap-1">
                    <Heart className="h-3.5 w-3.5" />
                    {item.likes}
                  </span>
                </div>
              </div>
            </div>
          ))}
        </div>
      </div>
    </section>
  )
}
