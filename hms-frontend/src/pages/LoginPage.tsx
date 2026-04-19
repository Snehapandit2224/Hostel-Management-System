import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { authAPI } from '../api/client';
import { useAuthStore } from '../store/authStore';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '../components/ui/card';
import { Input } from '../components/ui/input';
import { Label } from '../components/ui/label';
import { Button } from '../components/ui/button';
import { Alert, AlertDescription, AlertTitle } from '../components/ui/alert';
import { Badge } from '../components/ui/badge';
import { Separator } from '../components/ui/separator';
import { Spinner } from '../components/ui/spinner';
import { ShieldCheck, UserCircle2, KeyRound } from 'lucide-react';

export default function LoginPage() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();
  const login = useAuthStore((state) => state.login);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      console.log('[Login] Attempting login with:', username);
      const response = await authAPI.login(username, password);
      console.log('[Login] Full response:', response);
      console.log('[Login] Response data:', response.data);
      
      const apiResponse = response.data;
      if (!apiResponse.success) {
        setError(apiResponse.error || 'Login failed');
        return;
      }

      const authData = apiResponse.data;
      if (!authData) {
        setError('No auth data in response');
        return;
      }

      const { token, username: user, role, userId } = authData;
      
      console.log('[Login] Token received:', token ? token.substring(0, 30) + '...' : 'NO TOKEN');
      console.log('[Login] Role:', role);
      
      if (!token || token.length === 0) {
        setError('No token received from server. Token is empty.');
        console.error('[Login] Token is empty or missing');
        return;
      }

      // Verify token has the right format (3 parts separated by dots)
      if ((token.match(/\./g) || []).length !== 2) {
        setError('Invalid token format received from server');
        console.error('[Login] Invalid token format:', token);
        return;
      }
      
      let profile: any = null;
      try {
        const meResponse = await authAPI.getCurrentUser(token);
        profile = meResponse?.data?.data;
      } catch (profileError) {
        console.warn('[Login] Failed to fetch /auth/me. Falling back to login payload.', profileError);
      }

      // Construct user object (prefer enriched /auth/me data)
      const userObj = {
        id: profile?.id ?? userId,
        username: profile?.username ?? user,
        email: profile?.email ?? '',
        role: profile?.role ?? role,
        fullName: profile?.fullName ?? profile?.username ?? user,
      };
      
      console.log('[Login] Storing token and user:', { user: userObj, tokenLength: token.length });
      login(userObj, token);
      
      console.log('[Login] Redirecting based on role:', role);
      // Redirect based on role
      if (role === 'STUDENT') navigate('/student/dashboard');
      else if (role === 'WARDEN') navigate('/warden/dashboard');
      else if (role === 'ADMIN') navigate('/admin/dashboard');
      else if (role === 'MAINTENANCE_STAFF') navigate('/maintenance/dashboard');
      else navigate('/');
    } catch (err: any) {
      console.error('[Login] Error:', err);
      console.error('[Login] Error response:', err.response?.data);
      const message = 
        err.response?.data?.error || 
        err.response?.data?.message || 
        err.message || 
        'Login failed. Please try again.';
      setError(message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="relative min-h-screen overflow-hidden bg-slate-950 flex items-center justify-center px-4 py-10">
      <div className="absolute inset-0 bg-[radial-gradient(circle_at_20%_15%,rgba(34,211,238,0.18),transparent_45%),radial-gradient(circle_at_80%_80%,rgba(59,130,246,0.2),transparent_50%)]" />

      <Card className="relative z-10 w-full max-w-md border-white/15 bg-white/95 backdrop-blur shadow-2xl">
        <CardHeader className="space-y-3">
          <div className="flex items-center justify-between">
            <Badge variant="secondary" className="gap-1">
              <ShieldCheck className="h-3.5 w-3.5" />
              Secure Access
            </Badge>
            <span className="text-xs font-medium uppercase tracking-wider text-slate-500">HMS Portal</span>
          </div>
          <CardTitle className="text-3xl font-extrabold tracking-tight">Welcome back</CardTitle>
          <CardDescription>Sign in to continue to your hostel operations dashboard.</CardDescription>
        </CardHeader>

        <CardContent className="space-y-4">
          {error && (
            <Alert variant="destructive">
              <AlertTitle>Login failed</AlertTitle>
              <AlertDescription>{error}</AlertDescription>
            </Alert>
          )}

          <form onSubmit={handleSubmit} className="space-y-4">
            <div className="space-y-2">
              <Label htmlFor="username">Username</Label>
              <div className="relative">
                <UserCircle2 className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
                <Input
                  id="username"
                  type="text"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  className="pl-9"
                  placeholder="Enter your username"
                  required
                />
              </div>
            </div>

            <div className="space-y-2">
              <Label htmlFor="password">Password</Label>
              <div className="relative">
                <KeyRound className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
                <Input
                  id="password"
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className="pl-9"
                  placeholder="Enter your password"
                  required
                />
              </div>
            </div>

            <Button type="submit" disabled={loading} className="w-full gap-2 font-semibold">
              {loading && <Spinner size="sm" className="text-white" />}
              {loading ? 'Authenticating...' : 'Sign In'}
            </Button>
          </form>

          <Separator />

          <div className="rounded-lg border bg-slate-50 p-4 text-sm text-slate-700">
            <p className="mb-2 font-semibold text-slate-900">Demo Credentials</p>
            <div className="space-y-1 text-xs sm:text-sm">
              <p><span className="font-medium">Student:</span> student1 / student123</p>
              <p><span className="font-medium">Warden:</span> warden1 / warden123</p>
              <p><span className="font-medium">Admin:</span> admin / admin123</p>
              <p><span className="font-medium">Maintenance:</span> staff1 / staff123</p>
            </div>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
