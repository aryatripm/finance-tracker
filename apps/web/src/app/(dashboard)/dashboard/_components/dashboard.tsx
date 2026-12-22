"use client";

import Link from "next/link";
import {
  Activity,
  ArrowRight,
  BarChart3,
  Clock,
  Receipt,
  Settings,
  Wallet,
  Webhook,
} from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { usePermission } from "@/hooks/use-permission";
import { useAuthStore } from "@/lib/stores/auth-store";

interface QuickLinkCardProps {
  title: string;
  description: string;
  href: string;
  cta: string;
  icon: React.ReactNode;
}

function QuickLinkCard({
  title,
  description,
  href,
  cta,
  icon,
}: QuickLinkCardProps) {
  return (
    <Card className="flex flex-col justify-between transition-colors hover:border-primary/40">
      <CardHeader className="space-y-2">
        <div className="flex items-center justify-between gap-2">
          <div className="flex size-9 items-center justify-center rounded-lg bg-primary/10 text-primary">
            {icon}
          </div>
        </div>
        <CardTitle className="text-base">{title}</CardTitle>
        <CardDescription>{description}</CardDescription>
      </CardHeader>
      <CardContent>
        <Button asChild variant="outline" className="w-full justify-between">
          <Link href={href}>
            <span>{cta}</span>
            <ArrowRight className="size-4" />
          </Link>
        </Button>
      </CardContent>
    </Card>
  );
}

export default function Dashboard() {
  const user = useAuthStore((state) => state.user);
  const { canRead: canReadTransactions } = usePermission("transactions");
  const { canRead: canReadAssets } = usePermission("assets");
  const { canRead: canReadMonitoring } = usePermission("monitoring");

  if (!user) {
    return (
      <div className="flex flex-1 items-center justify-center p-4 min-h-[400px]">
        <p className="text-muted-foreground animate-pulse text-sm">
          Loading dashboard...
        </p>
      </div>
    );
  }

  const hasFinancialAccess = canReadTransactions || canReadAssets;
  const roleLabel =
    user.roles && user.roles.length > 0
      ? user.roles.map((r) => r.name).join(", ")
      : (user.role?.name ?? "USER");

  return (
    <div className="flex flex-1 flex-col gap-6 p-6">
      <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
        <div className="space-y-1">
          <h1 className="text-2xl font-bold tracking-tight sm:text-3xl">
            Hi, {user.username}
          </h1>
          <p className="text-muted-foreground text-sm">
            {hasFinancialAccess
              ? "Welcome back to your Finance Tracker workspace. Jump directly into a module below."
              : "Your account is active and ready. See your current access status below."}
          </p>
        </div>
        <Badge variant="secondary" className="w-fit uppercase">
          Role: {roleLabel}
        </Badge>
      </div>

      {!hasFinancialAccess && (
        <Card className="border-amber-500/30 bg-amber-500/5">
          <CardHeader>
            <div className="flex items-start gap-3">
              <div className="flex size-10 shrink-0 items-center justify-center rounded-lg bg-amber-500/15 text-amber-600 dark:text-amber-400">
                <Clock className="size-5" />
              </div>
              <div className="space-y-1">
                <CardTitle className="text-lg">
                  Account Active — Waiting for Financial Access
                </CardTitle>
                <CardDescription className="text-sm leading-relaxed">
                  New registrations start with the standard{" "}
                  <span className="font-medium text-foreground">USER</span>{" "}
                  role. Transactions, BCA statement import, integrations, and
                  asset tracking are unlocked once an administrator assigns the{" "}
                  <span className="font-medium text-foreground">FINANCIAL</span>{" "}
                  role to your account.
                </CardDescription>
              </div>
            </div>
          </CardHeader>
          <CardContent className="flex flex-wrap gap-3">
            <Button asChild>
              <Link href="/account">
                <Settings className="mr-2 size-4" />
                Manage Account &amp; Profile
              </Link>
            </Button>
            <Button variant="outline" asChild>
              <Link href="/">Back to Landing Page</Link>
            </Button>
          </CardContent>
        </Card>
      )}

      {(hasFinancialAccess || canReadMonitoring) && (
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {canReadTransactions && (
            <>
              <QuickLinkCard
                title="Financial Overview"
                description="Review income, expenses, and monthly spending trends at a glance."
                href="/transactions/overview"
                cta="Open Overview"
                icon={<BarChart3 className="size-4" />}
              />
              <QuickLinkCard
                title="Transactions & Import"
                description="Add transactions manually, organize categories, or import BCA PDF statements."
                href="/transactions"
                cta="View Transactions"
                icon={<Receipt className="size-4" />}
              />
              <QuickLinkCard
                title="Bank & App Integrations"
                description="Automate entry via Gmail email forwarding, iOS Shortcuts, or webhooks."
                href="/transactions/integrations"
                cta="Configure Integrations"
                icon={<Webhook className="size-4" />}
              />
            </>
          )}

          {canReadAssets && (
            <QuickLinkCard
              title="Asset Portfolio"
              description="Monitor cash balances, investments, and overall net worth allocation."
              href="/assets"
              cta="Manage Assets"
              icon={<Wallet className="size-4" />}
            />
          )}

          {canReadMonitoring && (
            <QuickLinkCard
              title="Server Monitoring"
              description="Inspect server health metrics, JVM runtime stats, and audit logs."
              href="/monitoring/server"
              cta="Open Monitoring"
              icon={<Activity className="size-4" />}
            />
          )}

          <QuickLinkCard
            title="Account & Security"
            description="Update your profile details, change password, or manage personal API keys."
            href="/account"
            cta="Account Settings"
            icon={<Settings className="size-4" />}
          />
        </div>
      )}
    </div>
  );
}
