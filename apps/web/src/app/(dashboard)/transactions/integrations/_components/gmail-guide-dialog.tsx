"use client";

import { useState } from "react";
import { Info } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import {
  ResponsiveDialog,
  ResponsiveDialogContent,
  ResponsiveDialogDescription,
  ResponsiveDialogHeader,
  ResponsiveDialogTitle,
} from "@/components/common/responsive-dialog";

export function GmailGuideDialog() {
  const [open, setOpen] = useState(false);

  return (
    <>
      <Button
        type="button"
        variant="outline"
        size="sm"
        onClick={() => setOpen(true)}
        className="gap-1.5"
      >
        <Info className="h-3.5 w-3.5" aria-hidden="true" />
        <span>Gmail Setup Guide</span>
      </Button>

      <ResponsiveDialog open={open} onOpenChange={setOpen}>
        <ResponsiveDialogContent className="sm:max-w-xl">
          <ResponsiveDialogHeader>
            <ResponsiveDialogTitle>Auto-Forwarding with Gmail</ResponsiveDialogTitle>
            <ResponsiveDialogDescription>
              Forward bank notification emails automatically to your private Finance Tracker alias.
            </ResponsiveDialogDescription>
          </ResponsiveDialogHeader>

          <div className="mt-2 space-y-4 text-sm text-muted-foreground">
            <div className="flex flex-wrap items-center gap-2 rounded-lg border bg-muted/40 p-3">
              <Badge variant="secondary">Supported Parser</Badge>
              <span className="text-foreground font-medium">
                BCA notification emails
              </span>
              <span className="text-xs">
                (e.g. <code>bca@bca.co.id</code> or <code>informasi@bca.co.id</code>)
              </span>
            </div>

            <ol className="list-decimal space-y-2.5 pl-5 leading-relaxed">
              <li>
                Copy your private forwarding address from the{" "}
                <strong className="text-foreground">Email Auto-Forward</strong> tab.
              </li>
              <li>
                Open Gmail, click the gear icon (Settings) and choose{" "}
                <strong className="text-foreground">See all settings</strong>.
              </li>
              <li>
                Go to the <strong className="text-foreground">Forwarding and POP/IMAP</strong> tab
                and click <strong className="text-foreground">Add a forwarding address</strong>.
              </li>
              <li>
                Paste your forwarding address and click{" "}
                <strong className="text-foreground">Next</strong> &rarr;{" "}
                <strong className="text-foreground">Proceed</strong> &rarr;{" "}
                <strong className="text-foreground">OK</strong>.
              </li>
              <li>
                Finance Tracker attempts to verify Google&apos;s confirmation link automatically. If
                manual confirmation is required, a{" "}
                <strong className="text-foreground">Verify Forwarding Link</strong> button will
                appear on your integration card (and in Integration Logs).
              </li>
              <li>
                Return to Gmail search options (filter icon in the search bar) and set{" "}
                <strong className="text-foreground">From</strong> to{" "}
                <code className="rounded bg-muted px-1.5 py-0.5 text-xs text-foreground">
                  bca@bca.co.id OR informasi@bca.co.id
                </code>
                .
              </li>
              <li>
                Click <strong className="text-foreground">Create filter</strong>, check{" "}
                <strong className="text-foreground">Forward it to</strong>, select your Finance
                Tracker address, and click <strong className="text-foreground">Create filter</strong>.
              </li>
            </ol>
          </div>
        </ResponsiveDialogContent>
      </ResponsiveDialog>
    </>
  );
}
