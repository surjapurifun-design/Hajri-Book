/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { CheckCircle2, FileCode2, FolderGit2, Smartphone, Users, FileText, MessageCircle } from 'lucide-react';

const features = [
  {
    icon: Smartphone,
    title: 'Daily Hajri',
    desc: 'Date navigator (Prev / Date Picker / Next), Absent / -0.5 / +0.5 controls, Advance (₹), Note, and live month bar.',
  },
  {
    icon: Users,
    title: 'Rate & Mazdoor (Max 20)',
    desc: 'Add, edit, and delete workers with daily rate and phone number. Stored offline in Jetpack DataStore.',
  },
  {
    icon: FileText,
    title: 'Offline PDF Export & Share',
    desc: 'Native Android PdfDocument reports for all workers or individual worker daily details, saved to Downloads.',
  },
  {
    icon: MessageCircle,
    title: 'WhatsApp Text Hisab',
    desc: 'One-tap Hindi/English monthly summary or individual worker hisab directly to WhatsApp.',
  },
];

const files = [
  'android/app/src/main/java/com/gulab/workerbook/MainActivity.kt',
  'android/app/src/main/java/com/gulab/workerbook/data/Models.kt',
  'android/app/src/main/java/com/gulab/workerbook/data/WorkerBookCalculations.kt',
  'android/app/src/main/java/com/gulab/workerbook/data/WorkerBookRepository.kt',
  'android/app/src/main/java/com/gulab/workerbook/pdf/PdfReportGenerator.kt',
  'android/app/src/main/java/com/gulab/workerbook/ui/WorkerBookViewModel.kt',
  'android/app/src/main/java/com/gulab/workerbook/ui/WorkerBookApp.kt',
  'android/app/src/main/java/com/gulab/workerbook/ui/screens/DailyHajriScreen.kt',
  'android/app/src/main/java/com/gulab/workerbook/ui/screens/WorkersScreen.kt',
  'android/app/src/main/java/com/gulab/workerbook/ui/screens/HisabScreen.kt',
  'android/app/src/test/java/com/gulab/workerbook/WorkerBookCalculationsTest.kt',
  '.github/workflows/android.yml',
];

export default function App() {
  return (
    <div className="min-h-screen bg-[#f4f6f9] text-[#1f2937]">
      <header className="sticky top-0 z-10 bg-[#1a3a7a] text-white shadow-md">
        <div className="mx-auto flex max-w-2xl items-center justify-between px-4 py-3.5">
          <div>
            <h1 className="text-lg font-bold leading-tight">Gulab Worker Book</h1>
            <p className="text-xs text-blue-100">Native Android Project (Kotlin + Jetpack Compose)</p>
          </div>
          <span className="rounded-lg border border-white/25 bg-white/15 px-3 py-1.5 text-center text-[11px] font-bold leading-tight">
            v1.0.0
            <br />
            API 24–34
          </span>
        </div>
      </header>

      <main className="mx-auto max-w-2xl space-y-4 p-4 pb-10">
        <section className="rounded-xl border border-[#bbf7d0] bg-[#dcfce7] p-4 text-[#166534]">
          <div className="flex items-start gap-2.5">
            <CheckCircle2 className="mt-0.5 h-5 w-5 shrink-0" />
            <div>
              <h2 className="text-sm font-bold">Native Android Source Code Ready</h2>
              <p className="mt-1 text-xs leading-relaxed">
                Complete Kotlin + Jetpack Compose + Material 3 project <code className="font-semibold">/android/</code> aur GitHub Actions workflow{' '}
                <code className="font-semibold">.github/workflows/android.yml</code> create ho chuka hai. APK compile karne ke liye repository GitHub par sync karein (is environment mein Android SDK/Gradle installed nahi hai).
              </p>
            </div>
          </div>
        </section>

        <section className="grid gap-3 sm:grid-cols-2">
          {features.map((item) => {
            const Icon = item.icon;
            return (
              <div key={item.title} className="rounded-xl border border-[#e5e7eb] bg-white p-4 shadow-sm">
                <div className="flex items-center gap-2 text-[#1a3a7a]">
                  <Icon className="h-4 w-4" />
                  <h3 className="text-sm font-bold">{item.title}</h3>
                </div>
                <p className="mt-1.5 text-xs leading-relaxed text-[#6b7280]">{item.desc}</p>
              </div>
            );
          })}
        </section>

        <section className="rounded-xl border border-[#e5e7eb] bg-white p-4 shadow-sm">
          <div className="mb-2.5 flex items-center gap-2 text-[#1a3a7a]">
            <FolderGit2 className="h-4 w-4" />
            <h2 className="text-sm font-bold">Next Step: Build APK via GitHub Actions</h2>
          </div>
          <ol className="list-decimal space-y-1.5 pl-5 text-xs leading-relaxed text-[#374151]">
            <li>AI Studio mein GitHub connect karein aur naya repo banayein (e.g. <strong>gulab-worker-book</strong>).</li>
            <li>Poora project repository mein push/sync karein.</li>
            <li>GitHub repo ke <strong>Actions</strong> tab mein <strong>Android APK Build &amp; Release</strong> workflow run hote hi <code>GulabWorkerBook-debug.apk</code> download kar sakte hain.</li>
            <li>Signed production APK ke liye optional signing secrets (<code>KEYSTORE_BASE64</code>, <code>KEYSTORE_PASSWORD</code>, <code>KEY_ALIAS</code>, <code>KEY_PASSWORD</code>) add karein.</li>
          </ol>
        </section>

        <section className="rounded-xl border border-[#e5e7eb] bg-white p-4 shadow-sm">
          <div className="mb-2.5 flex items-center gap-2 text-[#1a3a7a]">
            <FileCode2 className="h-4 w-4" />
            <h2 className="text-sm font-bold">Generated Native Android Files</h2>
          </div>
          <ul className="space-y-1 text-[11px] font-mono text-[#374151]">
            {files.map((file) => (
              <li key={file} className="rounded bg-[#f4f6f9] px-2.5 py-1.5 break-all">
                {file}
              </li>
            ))}
          </ul>
        </section>
      </main>
    </div>
  );
}
