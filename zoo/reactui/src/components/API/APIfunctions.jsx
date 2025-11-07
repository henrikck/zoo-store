import axios from "axios";

export const AddCart = async (path, cart) => {
  await axios.put(path, cart);
};

export const GetAnimals = async (path) => {
  console.log("Path: ", path);
  return axios
    .get(path)
    .then((response) => {
      console.log("GetAnimals: ", response.data);
      return response.data || [];
    })
    .catch((error) => {
      console.error(error);
      return [];
    });
};

export const MyCart = async (path, username) => {
  return axios.get(path, {
    params: { username: username },
  });
};
