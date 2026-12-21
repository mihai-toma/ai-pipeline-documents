// Refresh signal shared by the two panels. A new object means "reload silently".
// markedId is set when a favorite was marked: the middle reloads only if it shows the old or the new favorite.
export interface Sync {
  n: number
  markedId?: number
}
