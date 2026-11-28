import { Separator } from "@/components/ui/separator";

export default function AccountPreferences() {
  return (
    <section className="py-3">
      <div className="mx-auto max-w-7xl">
        <div className="grid grid-cols-1 gap-10 lg:grid-cols-3">
          <div className="flex flex-col space-y-1">
            <h3 className="font-semibold">Preferences</h3>
            <p className="text-muted-foreground text-sm">Manage your preferences and settings.</p>
          </div>
          <div className="space-y-6 lg:col-span-2">Test</div>
        </div>
        <Separator className="my-10" />
      </div>
    </section>
  );
}
