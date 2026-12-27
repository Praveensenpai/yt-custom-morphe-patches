"""Play Store icon lookup and README icon helpers."""

import re
import sys
import urllib.error
import urllib.request
from concurrent.futures import ThreadPoolExecutor
from html import unescape

PLAY_STORE_ICON_URL = "https://publicmetadata.co.uk"
BLANK_ICON_PATH = ".github/assets/blank-app-icon.svg"


class _NoRedirectHandler(urllib.request.HTTPRedirectHandler):
    """Makes a redirect raise an HTTPError instead of being followed."""

    def redirect_request(self, *args, **kwargs):
        return None


_no_redirect_opener = urllib.request.build_opener(_NoRedirectHandler)


def icon_api_status(url):
    """HTTP status of the icon API for a URL, or None if the request failed."""
    request = urllib.request.Request(
        url, method="HEAD", headers={"User-Agent": "patches-readme-generator"}
    )
    try:
        with _no_redirect_opener.open(request, timeout=15) as response:
            return response.status
    except urllib.error.HTTPError as ex:
        return ex.code
    except OSError as ex:
        sys.stderr.write(f"Icon lookup failed for {url}: {ex}\n")
        return None


def existing_icons(readme_text):
    """Icon of each package in the README index table, keyed by package name."""
    found = {}
    for line in readme_text.splitlines():
        img = re.search(r'<img src="([^"]*)"', line)
        package = re.search(r"\[`([^`]+)`\]\(https://play\.google\.com/", line)
        if img and package:
            found[unescape(package.group(1))] = unescape(img.group(1))
    return found


def resolve_icon(package_name, existing, overrides):
    """Icon of an app, or None if it could not be looked up."""
    override = overrides.get(package_name)
    if override:
        return override

    current = existing.get(package_name)
    if current:
        return current

    api_url = f"{PLAY_STORE_ICON_URL}/{package_name}"
    status = icon_api_status(api_url)
    if status is not None and 300 <= status < 400:
        print(f"Found icon for {package_name}")
        return api_url
    if status == 404:
        print(f"No icon for {package_name}, using the blank icon")
        return BLANK_ICON_PATH

    sys.stderr.write(f"Icon lookup failed for {package_name} (HTTP {status}), will retry next run\n")
    return None


def resolve_icons(package_names, existing, overrides):
    """Icon of each package, missing icons looked up in parallel."""
    with ThreadPoolExecutor(max_workers=8) as executor:
        resolved = executor.map(
            lambda name: resolve_icon(name, existing, overrides), package_names
        )
        return dict(zip(package_names, resolved))
