import useFetchState from "../util/useFetchState";
import {Table} from "reactstrap";
export default function DevelopersList() {
    const [developers, setDevelopers] = useFetchState(
        [],
        `/api/v1/developers`

    );
    const imgnotfound = "https://cdn-icons-png.flaticon.com/512/48/48639.png";
    const developersList = developers.map((developer) => {
        return (
            <tr key={developer.id}>
                <td className="text-center">{developer.name}</td>
                <td className="text-center">{developer.email}</td>
                <td className="text-center"><a href={developer.url}>{developer.url}</a></td>
                <td className="text-center">
                    <img src={developer.properties.picUrl ? developer.properties.picUrl : imgnotfound}
                         alt={developer.name} width="50px"/>
                </td>
            </tr>
        );
    });
    return (
        <div className="admin-page-container">
            <h1 className="text-center">Developers</h1>
            <div>
                <Table aria-label="developers" className="mt-4">
                        <thead>
                        <tr>
                            <th className="text-center">Name</th>
                            <th className="text-center">Email</th>
                            <th className="text-center">URL</th>
                            <th className="text-center">Picture</th>

                        </tr>
                        </thead>
                    <tbody>
                    {developersList}
                        </tbody>
                    </Table>
                </div>
        </div>
    );
}
