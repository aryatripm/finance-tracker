"use client";

import Link from "next/link";
import { Button } from "@/components/ui/button";
import { ThemeSwitch } from "@/components/common/theme-switch";
import { useAuthStore } from "@/lib/stores/auth-store";
import { TrackerLogo } from "./tracker-logo";
import { ArrowUpRight, Menu, X } from "lucide-react";
import { useState } from "react";

export function TrackerNavbar() {
  const user = useAuthStore((state) => state.user);
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const navLinks = [
    { label: "Auto-Sync", href: "#bank-sync" },
    { label: "Reports", href: "#cashflow" },
    { label: "FAQ", href: "#faq" },
  ];

  return (
    <header className="sticky top-0 z-50 w-full border-b border-border/40 bg-background/80 backdrop-blur-md">
      <div className="max-w-7xl mx-auto flex h-16 items-center justify-between px-4 sm:px-6 lg:px-8">
        {/* Brand */}
        <Link
          href="/"
          className="flex items-center gap-3 transition-opacity hover:opacity-90"
        >
          <TrackerLogo size={34} />
          <div className="flex flex-col">
            <span className="text-sm sm:text-base font-semibold tracking-tight text-foreground flex items-center gap-1.5">
              Finance Tracker
            </span>
          </div>
        </Link>

        {/* Desktop Nav Links */}
        <nav className="hidden lg:flex items-center gap-6 text-sm font-medium text-muted-foreground">
          {navLinks.map((link) => (
            <a
              key={link.label}
              href={link.href}
              className="hover:text-foreground transition-colors duration-150"
            >
              {link.label}
            </a>
          ))}
        </nav>

        {/* Actions & Theme */}
        <div className="flex items-center gap-2 sm:gap-3">
          <ThemeSwitch />

          {user ? (
            <Button size="sm" asChild className="rounded-lg h-9">
              <Link href="/dashboard" className="flex items-center gap-1.5">
                Dashboard
                <ArrowUpRight className="size-4" />
              </Link>
            </Button>
          ) : (
            <div className="flex items-center gap-2">
              <Button
                variant="ghost"
                size="sm"
                asChild
                className="hidden sm:inline-flex rounded-lg h-9"
              >
                <Link href="/login">Sign In</Link>
              </Button>
              <Button
                size="sm"
                asChild
                className="rounded-lg h-9 bg-foreground text-background hover:bg-foreground/90 font-medium"
              >
                <Link href="/register">Start Free</Link>
              </Button>
            </div>
          )}

          {/* Mobile Menu Toggle */}
          <Button
            variant="ghost"
            size="icon"
            className="lg:hidden rounded-lg"
            onClick={() => setMobileMenuOpen((prev) => !prev)}
            aria-label="Toggle Navigation Menu"
          >
            {mobileMenuOpen ? <X className="size-5" /> : <Menu className="size-5" />}
          </Button>
        </div>
      </div>

      {/* Mobile Menu Dropdown */}
      {mobileMenuOpen && (
        <div className="lg:hidden border-b border-border bg-background/95 backdrop-blur-md px-4 py-4 space-y-3">
          <nav className="flex flex-col space-y-2 text-sm font-medium">
            {navLinks.map((link) => (
              <a
                key={link.label}
                href={link.href}
                onClick={() => setMobileMenuOpen(false)}
                className="p-2 rounded-md hover:bg-muted text-muted-foreground hover:text-foreground transition-colors"
              >
                {link.label}
              </a>
            ))}
          </nav>
          <div className="pt-2 border-t border-border flex flex-col gap-2">
            {!user ? (
              <>
                <Button variant="outline" asChild className="w-full justify-center">
                  <Link href="/login">Sign In</Link>
                </Button>
                <Button asChild className="w-full justify-center">
                  <Link href="/register">Start Tracking Free</Link>
                </Button>
              </>
            ) : (
              <Button asChild className="w-full justify-center">
                <Link href="/dashboard">Open Dashboard</Link>
              </Button>
            )}
          </div>
        </div>
      )}
    </header>
  );
}
