@echo off
REM Sends a KantaSlip_*.txt file directly to the default Windows dot-matrix printer (TVS MSP 245 / Epson)
REM in RAW mode with ZERO Form Feed so the paper stops immediately on the very next line!
if "%~1"=="" (
  echo Drag and drop a downloaded KantaSlip_*.txt file onto this icon to print with exact next-line stop.
  pause
  exit /b
)
powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$file = '%~1'; " ^
  "$printer = (Get-CimInstance Win32_Printer | Where-Object { $_.Default -eq $true }).Name; " ^
  "if (-not $printer) { Write-Host 'No default printer found.'; exit 1 } " ^
  "$code = @' " ^
  "using System; using System.IO; using System.Runtime.InteropServices; " ^
  "public class RawPrinter { " ^
  "  [StructLayout(LayoutKind.Sequential, CharSet=CharSet.Ansi)] public class DOCINFOA { [MarshalAs(UnmanagedType.LPStr)] public string pDocName; [MarshalAs(UnmanagedType.LPStr)] public string pOutputFile; [MarshalAs(UnmanagedType.LPStr)] public string pDataType; } " ^
  "  [DllImport(\"winspool.Drv\", EntryPoint=\"OpenPrinterA\", SetLastError=true, CharSet=CharSet.Ansi)] public static extern bool OpenPrinter(string szPrinter, out IntPtr hPrinter, IntPtr pd); " ^
  "  [DllImport(\"winspool.Drv\", SetLastError=true)] public static extern bool ClosePrinter(IntPtr hPrinter); " ^
  "  [DllImport(\"winspool.Drv\", EntryPoint=\"StartDocPrinterA\", SetLastError=true, CharSet=CharSet.Ansi)] public static extern bool StartDocPrinter(IntPtr hPrinter, int level, [In, MarshalAs(UnmanagedType.LPStruct)] DOCINFOA di); " ^
  "  [DllImport(\"winspool.Drv\", SetLastError=true)] public static extern bool EndDocPrinter(IntPtr hPrinter); " ^
  "  [DllImport(\"winspool.Drv\", SetLastError=true)] public static extern bool StartPagePrinter(IntPtr hPrinter); " ^
  "  [DllImport(\"winspool.Drv\", SetLastError=true)] public static extern bool EndPagePrinter(IntPtr hPrinter); " ^
  "  [DllImport(\"winspool.Drv\", SetLastError=true)] public static extern bool WritePrinter(IntPtr hPrinter, IntPtr pBytes, int dwCount, out int dwWritten); " ^
  "  public static void SendFile(string printerName, string path) { " ^
  "    byte[] bytes = File.ReadAllBytes(path); IntPtr hPrinter; " ^
  "    if (!OpenPrinter(printerName, out hPrinter, IntPtr.Zero)) throw new Exception(\"Cannot open printer\"); " ^
  "    var di = new DOCINFOA { pDocName = \"Kanta Parchi\", pDataType = \"RAW\" }; " ^
  "    StartDocPrinter(hPrinter, 1, di); StartPagePrinter(hPrinter); " ^
  "    IntPtr pUnmanaged = Marshal.AllocCoTaskMem(bytes.Length); Marshal.Copy(bytes, 0, pUnmanaged, bytes.Length); " ^
  "    int written; WritePrinter(hPrinter, pUnmanaged, bytes.Length, out written); " ^
  "    Marshal.FreeCoTaskMem(pUnmanaged); EndPagePrinter(hPrinter); EndDocPrinter(hPrinter); ClosePrinter(hPrinter); " ^
  "  } " ^
  "} " ^
  "'@; Add-Type -TypeDefinition $code; [RawPrinter]::SendFile($printer, $file); Write-Host ('Printed cleanly to ' + $printer + ' (Stopped on next line).')"
