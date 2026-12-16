export type ValidResponse<T> = {
  status: number;
  headers: Headers;
  body: T;
};

// A response without content (a Unit response of wirespec) has an empty body, also when it is a 200
export const readJson = <T>(res: Response): Promise<T> =>
  res.text().then((text) => (text ? JSON.parse(text) : undefined));

export const validateResponse = <T>(
  res: Response,
): Promise<ValidResponse<T> | undefined> => {
  if (res.ok) {
    if (res.status === 204) {
      return Promise.resolve(undefined);
    }
    return readJson<T>(res).then((body) => ({
      status: res.status,
      headers: res.headers,
      body,
    }));
  }
  return res.text().then((text) => {
    throw new Error(text);
  });
};

export const checkResponse = <A>(
  it: ValidResponse<A> | undefined,
): ValidResponse<A> => {
  if (it) {
    return it;
  } else {
    throw new Error('No response');
  }
};

export type QueryParameters = {
  [key: string]: any;
};

export const toQueryString = (object: object): any =>
  Object.entries<any>(object)
    .filter(([_, value]) => value != null)
    .map(([key, value]) => `${key}=${value}`)
    .join('&');
