"use client";

import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogDescription,
  DialogFooter,
} from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { useAuditLogs } from "./audit-log-provider";

function tryParseJson(value?: string | null) {
  if (!value) return null;
  try {
    return JSON.parse(value);
  } catch (e) {
    return value;
  }
}

export default function AuditLogDialog() {
  const { open, setOpen, currentRow, setCurrentRow } = useAuditLogs();

  const onClose = () => {
    setOpen(null);
    // give closing animation a moment before clearing row
    setTimeout(() => setCurrentRow(null), 300);
  };

  const prettyOld = tryParseJson(currentRow?.oldValue ?? null);
  const prettyNew = tryParseJson(currentRow?.newValue ?? null);

  return (
    <>
      {currentRow && (
        <Dialog open={open === "view"} onOpenChange={(s) => !s && onClose()}>
          <DialogContent className="sm:max-w-2xl max-h-[85vh] overflow-y-auto">
            <DialogHeader className="text-start">
              <DialogTitle>Audit Log Detail</DialogTitle>
              <DialogDescription>Detail information for selected audit log entry.</DialogDescription>
            </DialogHeader>

            <div className="grid grid-cols-1 gap-4 py-2">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <h3 className="text-sm font-medium text-muted-foreground">Entity</h3>
                  <p className="mt-1">{currentRow.entityName}</p>
                </div>
                <div>
                  <h3 className="text-sm font-medium text-muted-foreground">Entity ID</h3>
                  <p className="mt-1">{currentRow.entityId}</p>
                </div>
                <div>
                  <h3 className="text-sm font-medium text-muted-foreground">Action</h3>
                  <p className="mt-1">{currentRow.action}</p>
                </div>
                <div>
                  <h3 className="text-sm font-medium text-muted-foreground">Status</h3>
                  <p className="mt-1">{currentRow.status}</p>
                </div>
                <div>
                  <h3 className="text-sm font-medium text-muted-foreground">Performed By</h3>
                  <p className="mt-1">{currentRow.performedBy}</p>
                </div>
                <div>
                  <h3 className="text-sm font-medium text-muted-foreground">Performed At</h3>
                  <p className="mt-1">{new Date(currentRow.performedAt).toLocaleString()}</p>
                </div>
                <div>
                  <h3 className="text-sm font-medium text-muted-foreground">Request Method</h3>
                  <p className="mt-1">{currentRow.requestMethod}</p>
                </div>
                <div>
                  <h3 className="text-sm font-medium text-muted-foreground">Request Path</h3>
                  <p className="mt-1">{currentRow.requestPath}</p>
                </div>
              </div>

              <div>
                <h3 className="text-sm font-medium text-muted-foreground">Old Value</h3>
                <div className="mt-1 overflow-auto rounded border bg-muted p-2 text-sm">
                  {prettyOld ? (
                    typeof prettyOld === "string" ? (
                      <pre className="whitespace-pre-wrap">{prettyOld}</pre>
                    ) : (
                      <pre>{JSON.stringify(prettyOld, null, 2)}</pre>
                    )
                  ) : (
                    <p className="text-muted-foreground">-</p>
                  )}
                </div>
              </div>

              <div>
                <h3 className="text-sm font-medium text-muted-foreground">New Value</h3>
                <div className="mt-1 overflow-auto rounded border bg-muted p-2 text-sm">
                  {prettyNew ? (
                    typeof prettyNew === "string" ? (
                      <pre className="whitespace-pre-wrap">{prettyNew}</pre>
                    ) : (
                      <pre>{JSON.stringify(prettyNew, null, 2)}</pre>
                    )
                  ) : (
                    <p className="text-muted-foreground">-</p>
                  )}
                </div>
              </div>

              {currentRow.errorMessage && (
                <div>
                  <h3 className="text-sm font-medium text-muted-foreground">Error Message</h3>
                  <div className="mt-1 overflow-auto rounded border bg-destructive/5 p-2 text-sm text-destructive">
                    <pre className="whitespace-pre-wrap">{currentRow.errorMessage}</pre>
                  </div>
                </div>
              )}
            </div>

            <DialogFooter>
              <Button variant="outline" onClick={onClose}>Close</Button>
            </DialogFooter>
          </DialogContent>
        </Dialog>
      )}
    </>
  );
}
