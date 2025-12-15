export const app_plat = {
  sell: "sell",
  buy: "buy",
  app_plat_key: "app_plat_key",
};

export const get_app_plat = () => {
  return window.localStorage.getItem(app_plat.app_plat_key);
};

export const set_app_plat = (val) => {
  localStorage.setItem(app_plat.app_plat_key, val);
};
