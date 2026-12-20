export function getApiErrorMessage(error, fallback = 'Something went wrong. Please try again.') {
  const data = error?.response?.data;

  if (data?.fieldErrors && Object.keys(data.fieldErrors).length > 0) {
    return Object.values(data.fieldErrors)[0];
  }

  return data?.message || error?.message || fallback;
}

export function getSuccessData(response, fallback = null) {
  return response?.success === true ? response.data : fallback;
}
