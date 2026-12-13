import argparse
import re
import shutil
import stat
import tempfile
import urllib.request
import zipfile
from pathlib import Path, PureWindowsPath


LIBRARY_NAMES = (
    "NvLowLatencyVk.dll",
    "nvngx_dlssg.dll",
    "sl.common.dll",
    "sl.dlss_g.dll",
    "sl.interposer.dll",
    "sl.pcl.dll",
    "sl.reflex.dll",
)
VERSION_FILE = ".streamline-version"


def sdk_complete(directory: Path) -> bool:
    return all(
        (directory / "bin/x64" / variant / name).is_file()
        for variant in ("", "development")
        for name in LIBRARY_NAMES
    )


def extract_sdk(archive: Path, destination: Path) -> None:
    root = destination.resolve()
    with zipfile.ZipFile(archive) as sdk:
        for entry in sdk.infolist():
            path = PureWindowsPath(entry.filename)
            if (path.drive or path.root or ".." in path.parts
                    or stat.S_ISLNK(entry.external_attr >> 16)
                    or not (root / entry.filename).resolve().is_relative_to(root)):
                raise ValueError(f"Unsafe path in SDK archive: {entry.filename}")
        sdk.extractall(destination)
    if not sdk_complete(destination):
        raise ValueError("The SDK is missing production or development DLLs required by Wisteria")


def download_sdk(version: str, output: Path) -> None:
    if not re.fullmatch(r"\d+\.\d+\.\d+", version):
        raise ValueError("Streamline version must use the x.y.z format, for example 2.14.16")
    marker = output / VERSION_FILE
    if marker.is_file() and marker.read_text(encoding="utf-8").strip() == version and sdk_complete(output):
        print(f"Reusing Streamline {version}: {output}", flush=True)
        return
    if output.exists() and not marker.is_file() and any(output.iterdir()):
        raise ValueError(f"Refusing to overwrite an unmanaged SDK directory; move it first: {output}")

    url = (f"https://github.com/NVIDIA-RTX/Streamline/releases/download/v{version}/"
           f"streamline-sdk-v{version}.zip")
    output.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix="streamline-download-") as download_dir, \
            tempfile.TemporaryDirectory(prefix=".streamline-extract-", dir=output.parent) as extract_dir:
        archive = Path(download_dir) / "sdk.zip"
        extracted = Path(extract_dir) / "sdk"
        print(f"Downloading Streamline {version}: {url}", flush=True)
        request = urllib.request.Request(url)
        with urllib.request.urlopen(request, timeout=10000) as response, archive.open("wb") as target:
            expected_size = response.headers.get("Content-Length")
            shutil.copyfileobj(response, target)
        actual_size = archive.stat().st_size
        if expected_size is not None and actual_size != int(expected_size):
            raise OSError(f"Incomplete SDK download: expected {expected_size} bytes, received {actual_size} bytes")
        extract_sdk(archive, extracted)
        (extracted / VERSION_FILE).write_text(version + "\n", encoding="utf-8")
        if output.exists():
            shutil.rmtree(output)
        extracted.rename(output)
    print(f"Streamline SDK saved to: {output}", flush=True)


def main() -> None:
    parser = argparse.ArgumentParser(description="Download the full Streamline x64 SDK from GitHub Releases.")
    parser.add_argument("--version", required=True, help="Streamline version, for example 2.14.16")
    parser.add_argument("--output", type=Path,
                        default=Path(__file__).resolve().parents[1] / "thirdparty/streamline_sdk",
                        help="SDK directory (default: modules/wisteria/thirdparty/streamline_sdk)")
    args = parser.parse_args()
    try:
        download_sdk(args.version, args.output.resolve())
    except (OSError, ValueError, zipfile.BadZipFile) as error:
        parser.exit(1, f"Failed to download Streamline SDK: {error}\n")


if __name__ == "__main__":
    main()
