const https = require('https');

const crops = [
  "Tomato", "Potato", "Onion", "Eggplant", "Carrot", "Beetroot", "Cabbage", "Cauliflower", "Okra", "Spinach", "Cucumber", "Pumpkin",
  "Mango", "Banana", "Apple", "Orange", "Grape", "Papaya", "Guava", "Watermelon", "Pineapple", "Pomegranate",
  "Rice", "Wheat", "Maize", "Millet", "Commercial sorghum", "Pigeon pea", "Mung bean", "Vigna mungo", "Chickpea", "Lentil",
  "Peanut", "Soybean", "Sunflower seed", "Mustard seed", "Sesame",
  "Cotton", "Sugarcane", "Tea", "Coffee bean", "Natural rubber",
  "Chili pepper", "Turmeric", "Coriander", "Cumin", "Cardamom", "Black pepper"
];

async function fetchImage(crop) {
  return new Promise((resolve) => {
    https.get(`https://en.wikipedia.org/w/api.php?action=query&titles=${encodeURIComponent(crop)}&prop=pageimages&format=json&pithumbsize=600`, (res) => {
      let data = '';
      res.on('data', chunk => data += chunk);
      res.on('end', () => {
        try {
          const json = JSON.parse(data);
          const pages = json.query.pages;
          const pageId = Object.keys(pages)[0];
          if (pageId !== "-1" && pages[pageId].thumbnail) {
            resolve(pages[pageId].thumbnail.source);
          } else {
            resolve('');
          }
        } catch(e) {
          resolve('');
        }
      });
    }).on('error', () => resolve(''));
  });
}

async function main() {
  const map = {};
  for (const crop of crops) {
    const url = await fetchImage(crop);
    map[crop] = url;
  }
  console.log(JSON.stringify(map, null, 2));
}

main();
