
import requests
from concurrent.futures import ThreadPoolExecutor
from threading import Barrier

URL = "http://localhost:8080/api/v1/products/1/inventory/reduce"

TOKEN = "PASTE_YOUR_ADMIN_JWT_HERE"

headers = {
    "Authorization": f"Bearer {TOKEN}",
    "Content-Type": "application/json"
}

barrier = Barrier(2)

def reduce_stock(request_number):
    barrier.wait()

    response = requests.patch(
        URL,
        headers=headers,
        json={"quantity": 1}
    )

    return (
        f"Request {request_number}: "
        f"Status={response.status_code}, "
        f"Response={response.text}"
    )

with ThreadPoolExecutor(max_workers=2) as executor:
    results = list(executor.map(reduce_stock, [1, 2]))

for result in results:
    print(result)
