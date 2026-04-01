export function openRecommendationStream(url: string, onChunk: (event: string, data: string) => void) {
  const source = new EventSource(url, { withCredentials: false });
  source.addEventListener('meta', (e) => onChunk('meta', (e as MessageEvent).data));
  source.addEventListener('chunk', (e) => onChunk('chunk', (e as MessageEvent).data));
  source.addEventListener('done', (e) => onChunk('done', (e as MessageEvent).data));
  source.onerror = () => {
    onChunk('error', 'stream error');
    source.close();
  };
  return source;
}
