import json

with open('restaurant-menu.json', 'r', encoding='utf-8-sig') as f:
    data = json.load(f)

result = {}
for restaurant, items in data.items():
    if not items:
        category = None
    else:
        # Assuming all items in a restaurant have the same category
        category = items[0].get('category')
    # Remove category from each item
    items_without_category = []
    for item in items:
        new_item = {k: v for k, v in item.items() if k != 'category'}
        items_without_category.append(new_item)
    result[restaurant] = {
        'category': category,
        'items': items_without_category
    }

with open('transformed-menu.json', 'w', encoding='utf-8') as f:
    json.dump(result, f, indent=2, ensure_ascii=False)

print('Transformation complete. Output written to transformed-menu.json')