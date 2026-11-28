"use client";

import Link from "next/link";
import { Button } from "@/components/ui/button";
import { ArrowRight, BookOpen } from "lucide-react";

export function CtaSection() {
  return (
    <section className="relative w-full px-4 sm:px-6 lg:px-8 py-20 sm:py-28 max-w-7xl mx-auto text-center flex flex-col items-center overflow-hidden">
      {/* Background soft glow */}
      <div className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[500px] h-[300px] bg-success/10 blur-[120px] rounded-full pointer-events-none -z-10" />

      <h2 className="text-3xl sm:text-5xl font-extrabold text-foreground tracking-tight max-w-3xl leading-tight">
        Ready for automated tracking and clear financial reports?
      </h2>
      <p className="text-base sm:text-lg text-muted-foreground mt-4 mb-8 sm:mb-10 max-w-xl text-balance">
        Start logging transactions automatically and gain full clarity over your daily cash flow and asset portfolio.
      </p>

      <div className="flex flex-col sm:flex-row items-center gap-3 w-full sm:w-auto">
        <Button
          size="lg"
          asChild
          className="w-full sm:w-auto h-11 px-8 rounded-lg bg-foreground text-background hover:bg-foreground/90 font-medium transition-all shadow-sm"
        >
          <Link href="/register" className="flex items-center justify-center gap-2">
            Start Tracking Free
            <ArrowRight className="size-4" />
          </Link>
        </Button>
        <Button
          variant="outline"
          size="lg"
          asChild
          className="w-full sm:w-auto h-11 px-6 rounded-lg border-border bg-card/60 backdrop-blur-sm text-foreground hover:bg-muted font-medium transition-colors"
        >
          <Link href="/dashboard" className="flex items-center justify-center gap-2">
            <BookOpen className="size-4 text-muted-foreground" />
            Explore Dashboard
          </Link>
        </Button>
      </div>
    </section>
  );
}
