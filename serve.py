#!/usr/bin/env python3
"""Minimal static HTTP server for logisim-web-core with gzip and no-cache headers."""

import gzip
import mimetypes
import os
import sys
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer

COMPRESSIBLE_EXTS = {".js", ".mjs", ".html", ".htm", ".css", ".json", ".svg", ".txt", ".circ", ".xml"}


class Handler(SimpleHTTPRequestHandler):
    def end_headers(self):
        self.send_header("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0")
        self.send_header("Pragma", "no-cache")
        self.send_header("Expires", "0")
        super().end_headers()

    def _serve_file(self, send_body: bool):
        path = self.translate_path(self.path)
        if os.path.isdir(path):
            for idx in ("index.html", "index.htm"):
                candidate = os.path.join(path, idx)
                if os.path.exists(candidate):
                    path = candidate
                    break
            else:
                if send_body:
                    return super().do_GET()
                return super().do_HEAD()

        if not os.path.isfile(path):
            self.send_error(404, "File not found")
            return

        ext = os.path.splitext(path)[1].lower()
        accept_enc = self.headers.get("Accept-Encoding", "")
        use_gzip = ext in COMPRESSIBLE_EXTS and "gzip" in accept_enc.lower()

        try:
            with open(path, "rb") as f:
                data = f.read()
        except OSError:
            self.send_error(404, "File not found")
            return

        if use_gzip:
            data = gzip.compress(data, compresslevel=6)

        ctype, _ = mimetypes.guess_type(path)
        if ctype is None:
            ctype = "application/octet-stream"
        if ctype.startswith("text/") or ctype in ("application/javascript", "application/json"):
            ctype = f"{ctype}; charset=utf-8"

        self.send_response(200)
        self.send_header("Content-Type", ctype)
        if use_gzip:
            self.send_header("Content-Encoding", "gzip")
            self.send_header("Vary", "Accept-Encoding")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        if send_body:
            self.wfile.write(data)

    def do_GET(self):
        self._serve_file(send_body=True)

    def do_HEAD(self):
        self._serve_file(send_body=False)


def main():
    port = int(sys.argv[1]) if len(sys.argv) > 1 else 8000
    root = os.path.dirname(os.path.abspath(__file__))
    os.chdir(root)
    server = ThreadingHTTPServer(("0.0.0.0", port), Handler)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()


if __name__ == "__main__":
    main()
