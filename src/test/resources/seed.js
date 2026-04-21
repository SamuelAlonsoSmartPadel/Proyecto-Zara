db = db.getSiblingDB('test');

db.prices.insertMany([
  {
    brandId: 1,
    productId: 35455,
    priceList: 1,
    priority: 0,
    startDate: ISODate("2020-06-14T00:00:00"),
    endDate: ISODate("2020-12-31T23:59:59"),
    price: 35.50,
    curr: "EUR"
  }
]);