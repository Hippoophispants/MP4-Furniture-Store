# MP4 Furniture Catalog Package

Master copy of the 48-product catalog, the product photos, and their sources.
Team: ICS2608 MP4 — Online Furniture Store.

---

## 1. What's inside

| File / folder | What it is |
|---|---|
| `catalog.pdf` | Printable catalog: all 48 products with photos, grouped by category |
| `catalog.csv` | The product data (48 rows) — the master list for editing |
| `image-sources.csv` | Where each photo came from (photographer, URL, API) |
| `images/` | All 48 product photos, named to match `catalog.csv` |
| `README.md` | This file |

**This folder is an archive — the website does not read it directly.**
The running app uses:

- `MP4-Furniture-Store\src\java\models\ProductCatalog.java` → the product data as Java
- `MP4-Furniture-Store\web\assets\images\products\` → the photos the site displays

So: edit here → copy the change into the project → redeploy.

---

## 2. `catalog.csv` columns

```
id,name,category,price_php,description,image_query,image_filename
```

| Column | Meaning |
|---|---|
| `id` | Unique code: category prefix + 2 digits (`BED-01`, `SOF-03`) |
| `name` | Product name shown on the card |
| `category` | One of the 8 categories (see table below) |
| `price_php` | Price in pesos, **number only** — no `₱`, no commas |
| `description` | One sentence shown under the name |
| `image_query` | Search phrase used to find the photo (internal, not displayed) |
| `image_filename` | Exact photo filename, e.g. `bed-01.jpg` |

### Categories and prefixes

| Category | Prefix | Filename start |
|---|---|---|
| Beds | `BED-` | `bed-` |
| Mattresses | `MAT-` | `mattress-` |
| Sofas & Sectionals | `SOF-` | `sofa-` |
| Chairs | `CHR-` | `chair-` |
| Tables | `TBL-` | `table-` |
| Desks | `DSK-` | `desk-` |
| Cabinets & Wardrobes | `CAB-` | `cabinet-` |
| Shelves & Bookcases | `SHF-` | `shelf-` |

---

## 3. `image-sources.csv` columns

```
image_filename, product_id, product_name, photographer, source_url, image_query, pixabay_id, api
```

All photos were sourced from **Pixabay** under the
[Pixabay Content License](https://pixabay.com/service/license-summary/):
free to use, including commercial use, **no attribution required**.
We keep this file anyway so every image is traceable.

If you swap a photo, add a new row (or edit the existing one) so the credits stay accurate.

---

## 4. How the website uses this data

1. `ProductCatalog.java` holds all 48 products as `Product` objects.
2. `products.jsp` loops over `ProductCatalog.ALL` with a JSP scriptlet and renders a card per item.
3. Each card loads its photo **by filename only**, from
   `web/assets/images/products/<image_filename>`.

Because the image is referenced by name, the file in the project folder **must** have exactly the same filename as the `image_filename` column.

---

## 5. How to edit a product (name, price, description, category)

1. Open `catalog.csv` in Excel or any text editor.
2. Change the value you want (keep the columns and commas intact).
3. Open `MP4-Furniture-Store\src\java\models\ProductCatalog.java`.
4. Find the matching line and change it the same way. Example of one entry:

   ```java
   items.add(new Product("BED-01", "Nesta Bed Frame", 8990,
       "Single wooden bed frame in white pine with slatted base and curved headboard.",
       "Beds", "bed-01.jpg", "white wooden single bed frame"));
   ```

   Constructor order:
   `new Product(id, name, price, description, category, image, imageQuery)`
5. In NetBeans: **Run** the project again, then press `Ctrl+F5` in the browser.

> Editing `catalog.csv` alone changes nothing on the website.
> The Java file is what the site actually reads.

---

## 6. How to swap a photo

1. Find the product's `image_filename` in `catalog.csv`
   (example: `Lova Two-Seater Sofa` → `sofa-01.jpg`).
2. Get a new **landscape** photo (`.jpg`), ideally 800–1200 px wide, under ~300 KB.
3. Save it into the project with the **exact same filename**, overwriting the old one:
   ```
   MP4-Furniture-Store\web\assets\images\products\sofa-01.jpg
   ```
4. Also replace the copy in this package so the archive stays in sync:
   ```
   MP4-Catalog-Package\images\sofa-01.jpg
   ```
5. Optional but recommended: update that photo's row in `image-sources.csv`.
6. If the new photo clearly shows something different (different color, size, or material),
   update the `description` in **both** `catalog.csv` and `ProductCatalog.java`.
7. In NetBeans: **Run** again, then `Ctrl+F5`.

**Rules that prevent broken images**

- Keep the `.jpg` extension. Do not rename `sofa-01.jpg` to `sofa-01.png`.
- Filenames are case-sensitive on the server: `sofa-01.jpg` ≠ `Sofa-01.jpg`.
- Use the same aspect ratio for all photos, or the grid will look uneven.
- Do not leave spaces in filenames.

---

## 7. How to add a brand-new product

1. Add a row to `catalog.csv`:
   - unique `id` (e.g. `DSK-07`)
   - unique `image_filename` (e.g. `desk-07.jpg`)
   - price as a plain number
2. Put `desk-07.jpg` in **both**:
   - `MP4-Furniture-Store\web\assets\images\products\`
   - `MP4-Catalog-Package\images\`
3. Add a matching line in `ProductCatalog.java`, following the same format as the others:

   ```java
   items.add(new Product("DSK-07", "Nordvik Desk", 7990,
       "Compact oak desk with one drawer and cable cutout.",
       "Desks", "desk-07.jpg", "oak desk drawer"));
   ```
4. Run the project again.

---

## 8. Regenerating the PDF

`catalog.pdf` is a snapshot. After you edit products or swap photos, the PDF will be outdated.
Ask the AI agent to rebuild it from the updated `catalog.csv` + `images/`, or re-export it
from the running `products.jsp` page with your browser's **Print → Save as PDF**.

---

## 9. Troubleshooting

| Problem | Likely cause | Fix |
|---|---|---|
| Image shows as broken / missing | Filename typo or file not in the project folder | Match `image_filename` exactly; re-check the folder |
| Image is wrong size | Different aspect ratio | Crop/resize to landscape (e.g. 4:3) |
| Price/description didn't change | Edited CSV but not `ProductCatalog.java` | Update the Java line, then redeploy |
| Change not visible in browser | Cached page or not redeployed | NetBeans **Run**, then `Ctrl+F5` |
| Card layout looks messy | Mixed image sizes or long descriptions | Resize images; keep descriptions to one sentence |

---

## 10. AI usage

The catalog text and images were assembled with AI assistance (see the project's
`AI-DECLARATION.md`). Photos are from Pixabay and are free to use; the product
names and descriptions are original for this project.
