"""Check the public search2 contract used by Android."""
import json
from urllib.parse import urlencode
from urllib.request import Request, urlopen

params = dict(query="Kingdom Come: Deliverance II Royal Edition", searchmode=10,
              sortmode=2, pagesize=100, pagenum=1, owner=1, details=1,
              checkhidesales=1, host="plati.market")
url = "https://api.digiseller.com/api/products/search2?" + urlencode(params)
with urlopen(Request(url, headers={"Accept": "application/json"}), timeout=30) as response:
    root = json.load(response)
rows = root.get("content", {}).get("items") or root.get("items") or root.get("result", {}).get("items")
if isinstance(rows, dict):
    rows = rows.get("item")
if root.get("retval") != 0 or not rows:
    raise RuntimeError("Plati search2 has no usable rows")
for row in rows:
    name = row.get("name")
    if isinstance(name, list):
        name = " ".join(entry.get("value", "") for entry in name)
    if (row.get("product_id") or row.get("id") or row.get("id_goods")) and "royal edition" in (name or "").lower():
        print("Plati search2 OK", len(rows))
        break
else:
    raise RuntimeError("Missing Royal Edition product IDs or titles")
